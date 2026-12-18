package Appointment.service;

import Appointment.exception.AppointmentException;
import Appointment.model.*;
import Appointment.repository.QueueRepository;
import java.io.IOException;
import java.util.*;

public class QueueService {
    private final QueueRepository queueRepository;
    private final AppointmentService appointmentService;
    private int nextNumber = 1;

    public QueueService(QueueRepository queueRepository, AppointmentService appointmentService) {
        this.queueRepository = Objects.requireNonNull(queueRepository, "Queue repository is required.");
        this.appointmentService = Objects.requireNonNull(appointmentService, "Appointment service is required.");
        for (QueueToken token : queueRepository.findAll()) {
            String number = token.getTokenNumber().substring(1);
            try {
                long candidate = Long.parseLong(number) + 1;
                if (candidate > Integer.MAX_VALUE) throw new IllegalStateException("Queue token sequence exhausted.");
                nextNumber = Math.max(nextNumber, (int) candidate);
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Invalid saved queue token number: " + token.getTokenNumber(), e);
            }
        }
    }

    public synchronized QueueToken checkIn(String appointmentId) throws AppointmentException {
        Appointment appointment = appointmentService.get(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.BOOKED)
            throw new AppointmentException("Only booked appointments can be checked in.");
        if (queueRepository.findByAppointmentId(appointmentId) != null)
            throw new AppointmentException("This appointment already has a queue token.");
        if (nextNumber == Integer.MAX_VALUE)
            throw new AppointmentException("Queue token sequence exhausted.");

        QueueToken token = new QueueToken(String.format("Q%03d", nextNumber), appointment);
        try {
            queueRepository.add(token);
            nextNumber++;
        } catch (IOException e) {
            throw new AppointmentException("Could not save queue token.", e);
        }
        try {
            appointmentService.changeStatus(appointmentId, AppointmentStatus.CHECKED_IN);
        } catch (AppointmentException e) {
            // Compensate if appointment status update fails after token persistence.
            try { queueRepository.remove(token); }
            catch (IOException rollbackError) { e.addSuppressed(rollbackError); }
            throw e;
        }
        return token;
    }

    public synchronized QueueToken callNext(String doctorId) throws AppointmentException {
        if (doctorId == null || !doctorId.matches("DOC-[1-9][0-9]*"))
            throw new AppointmentException("A valid doctor ID (DOC-number) is required.");
        List<QueueToken> allTokens = queueRepository.findAll();
        for (QueueToken token : allTokens) {
            if (token.getDoctorId().equals(doctorId)
                    && (token.getQueueStatus() == QueueStatus.CALLED
                    || token.getQueueStatus() == QueueStatus.IN_CONSULTATION))
                throw new AppointmentException("This doctor already has a called patient or an active consultation.");
        }
        List<QueueToken> waiting = new ArrayList<>(allTokens);
        waiting.removeIf(t -> !t.getDoctorId().equals(doctorId) || t.getQueueStatus() != QueueStatus.WAITING);
        waiting.sort(Comparator.comparingInt((QueueToken t) -> t.getPriority().getValue())
                .thenComparing(QueueToken::getCheckInTime));
        if (waiting.isEmpty()) return null;
        QueueToken next = waiting.get(0);
        next.changeQueueStatus(QueueStatus.CALLED);
        save(next);
        return next;
    }

    public synchronized void cancelAppointment(String appointmentId) throws AppointmentException {
        Appointment appointment = appointmentService.get(appointmentId);
        QueueToken token = queueRepository.findByAppointmentId(appointmentId);
        if (token != null && token.getQueueStatus() != QueueStatus.WAITING
                && token.getQueueStatus() != QueueStatus.CALLED)
            throw new AppointmentException("A patient cannot be cancelled from the queue at this stage.");
        appointmentService.cancel(appointmentId);
        if (token != null) {
            token.changeQueueStatus(QueueStatus.CANCELLED);
            save(token);
        }
    }

    public synchronized void markNoResponse(String appointmentId) throws AppointmentException {
        QueueToken token = requireToken(appointmentId);
        if (token.getQueueStatus() != QueueStatus.CALLED)
            throw new AppointmentException("Only a called patient can be marked as no response.");
        token.changeQueueStatus(QueueStatus.NO_RESPONSE);
        save(token);
        appointmentService.changeStatus(appointmentId, AppointmentStatus.NO_SHOW);
    }

    public synchronized void startConsultation(String appointmentId) throws AppointmentException {
        QueueToken token = requireToken(appointmentId);
        if (token.getQueueStatus() != QueueStatus.CALLED)
            throw new AppointmentException("Patient must be called before consultation starts.");
        appointmentService.changeStatus(appointmentId, AppointmentStatus.IN_PROGRESS);
        token.changeQueueStatus(QueueStatus.IN_CONSULTATION);
        save(token);
    }

    public synchronized void finishConsultation(String appointmentId) throws AppointmentException {
        QueueToken token = requireToken(appointmentId);
        if (token.getQueueStatus() != QueueStatus.IN_CONSULTATION)
            throw new AppointmentException("Patient is not currently in consultation.");
        appointmentService.changeStatus(appointmentId, AppointmentStatus.COMPLETED);
        token.changeQueueStatus(QueueStatus.COMPLETED);
        save(token);
    }

    public List<QueueToken> getQueue() { return queueRepository.findAll(); }

    private QueueToken requireToken(String appointmentId) throws AppointmentException {
        if (appointmentId == null || !appointmentId.matches("APT-[1-9][0-9]*"))
            throw new AppointmentException("A valid appointment ID (APT-number) is required.");
        QueueToken token = queueRepository.findByAppointmentId(appointmentId);
        if (token == null) throw new AppointmentException("Queue token not found for appointment " + appointmentId);
        return token;
    }

    private void save(QueueToken token) throws AppointmentException {
        try { queueRepository.update(token); }
        catch (IOException e) { throw new AppointmentException("Could not update queue data.", e); }
    }
}
