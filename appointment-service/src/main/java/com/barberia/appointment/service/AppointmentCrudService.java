package com.barberia.appointment.service;

import com.barberia.appointment.dto.AppointmentResponse;
import com.barberia.appointment.dto.AppointmentUpsertRequest;
import com.barberia.appointment.dto.AvailableSlotResponse;
import com.barberia.appointment.messaging.AppointmentEventPublisher;
import com.barberia.appointment.model.Appointment;
import com.barberia.appointment.model.AppointmentStatus;
import com.barberia.appointment.repository.AppointmentRepository;
import com.barberia.appointment.repository.BarberServiceRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class AppointmentCrudService {
    private final AppointmentRepository appointmentRepository;
    private final BarberServiceRepository barberServiceRepository;
    private final AppointmentEventPublisher eventPublisher;

    public AppointmentCrudService(
            AppointmentRepository appointmentRepository,
            BarberServiceRepository barberServiceRepository,
            AppointmentEventPublisher eventPublisher
    ) {
        this.appointmentRepository = appointmentRepository;
        this.barberServiceRepository = barberServiceRepository;
        this.eventPublisher = eventPublisher;
    }

    public Flux<AppointmentResponse> list() {
        return appointmentRepository.findAll().map(this::toResponse);
    }

    public Mono<AppointmentResponse> getById(UUID id) {
        return appointmentRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada")))
                .map(this::toResponse);
    }

    public Mono<AppointmentResponse> create(AppointmentUpsertRequest request) {
        return barberServiceRepository.findById(request.serviceId())
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Servicio no existe")))
                .flatMap(service -> {
                    var start = request.startTime();
                    var end = request.endTime() == null ? start.plusMinutes(service.getDurationMinutes()) : request.endTime();
                    return assertNoCollision(start, end, null)
                            .then(Mono.defer(() -> {
                                var appointment = new Appointment();
                                appointment.setClientId(request.clientId());
                                appointment.setServiceId(request.serviceId());
                                appointment.setStartTime(start);
                                appointment.setEndTime(end);
                                appointment.setStatus(request.status() == null ? AppointmentStatus.SCHEDULED : request.status());
                                appointment.setNotes(request.notes());
                                appointment.setCreatedAt(OffsetDateTime.now());
                                return appointmentRepository.save(appointment)
                                        .flatMap(saved -> eventPublisher.publish("created", saved).thenReturn(saved))
                                        .map(this::toResponse);
                            }));
                });
    }

    public Mono<AppointmentResponse> update(UUID id, AppointmentUpsertRequest request) {
        return appointmentRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada")))
                .flatMap(existing -> barberServiceRepository.findById(request.serviceId())
                        .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Servicio no existe")))
                        .flatMap(service -> {
                            var start = request.startTime();
                            var end = request.endTime() == null ? start.plusMinutes(service.getDurationMinutes()) : request.endTime();
                            return assertNoCollision(start, end, id).then(Mono.defer(() -> {
                                existing.setClientId(request.clientId());
                                existing.setServiceId(request.serviceId());
                                existing.setStartTime(start);
                                existing.setEndTime(end);
                                existing.setStatus(request.status() == null ? existing.getStatus() : request.status());
                                existing.setNotes(request.notes());
                                return appointmentRepository.save(existing)
                                        .flatMap(saved -> eventPublisher.publish("updated", saved).thenReturn(saved))
                                        .map(this::toResponse);
                            }));
                        }));
    }

    public Mono<Void> delete(UUID id) {
        return appointmentRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada")))
                .flatMap(appointment -> {
                    appointment.setStatus(AppointmentStatus.CANCELLED);
                    return appointmentRepository.save(appointment)
                            .flatMap(saved -> eventPublisher.publish("cancelled", saved).thenReturn(saved))
                            .flatMap(appointmentRepository::delete);
                });
    }

    public Flux<AvailableSlotResponse> available(LocalDate date) {
        var day = date == null ? LocalDate.now(ZoneOffset.UTC) : date;
        var start = day.atTime(8, 0).atOffset(ZoneOffset.UTC);
        var end = day.atTime(20, 0).atOffset(ZoneOffset.UTC);
        return appointmentRepository.findByStartTimeBetween(start, end)
                .collectList()
                .flatMapMany(appointments -> Flux.range(0, 24)
                        .map(i -> {
                            var slotStart = start.plusMinutes(i * 30L);
                            var slotEnd = slotStart.plusMinutes(30);
                            var isBusy = appointments.stream()
                                    .anyMatch(a -> a.getStartTime().isBefore(slotEnd) && a.getEndTime().isAfter(slotStart));
                            return new AvailableSlotResponse(slotStart, slotEnd, !isBusy);
                        }));
    }

    private Mono<Void> assertNoCollision(OffsetDateTime start, OffsetDateTime end, UUID exceptId) {
        return appointmentRepository.findByStartTimeBetween(start.minusHours(4), end.plusHours(4))
                .filter(existing -> exceptId == null || !existing.getId().equals(exceptId))
                .filter(existing -> existing.getStartTime().isBefore(end) && existing.getEndTime().isAfter(start))
                .next()
                .flatMap(conflict -> Mono.error(new ResponseStatusException(HttpStatus.CONFLICT, "Horario no disponible")))
                .then();
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getClientId(),
                appointment.getServiceId(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getStatus(),
                appointment.getNotes(),
                appointment.getCreatedAt()
        );
    }
}
