package Appointment.facadePattern;

import Appointment.exception.AppointmentException;
import Appointment.model.*;
import Appointment.service.AppointmentService;
import Appointment.service.QueueService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public class AppointmentFacade {
    private final AppointmentService appointmentService;
    private final QueueService queueService;

    public AppointmentFacade(AppointmentService appointmentService, QueueService queueService) {
        this.appointmentService = appointmentService;
        this.queueService = queueService;
    }

    public Appointment bookAppointment(String patientId, String doctorId, String departmentId,
                                       LocalDate date, LocalTime start, LocalTime end, AppointmentPriority priority) throws AppointmentException {
        return appointmentService.book(patientId, doctorId, departmentId, date, start, end, priority);
    }

    public void rescheduleAppointment(String id, LocalDate date, LocalTime start, LocalTime end) throws AppointmentException {
        appointmentService.reschedule(id, date, start, end);
    }

    public void cancelAppointment(String id)
            throws AppointmentException { queueService.cancelAppointment(id); }
    public QueueToken checkInPatient(String appointmentId)
            throws AppointmentException { return queueService.checkIn(appointmentId); }
    public QueueToken callNextPatient(String doctorId)
            throws AppointmentException { return queueService.callNext(doctorId); }
    public void markPatientNoResponse(String appointmentId)
            throws AppointmentException { queueService.markNoResponse(appointmentId); }
    public void startConsultation(String appointmentId)
            throws AppointmentException { queueService.startConsultation(appointmentId); }
    public void completeConsultation(String appointmentId)
            throws AppointmentException { queueService.finishConsultation(appointmentId); }
    public List<Appointment> getAppointments() {
        return appointmentService.getAll(); }
    public List<QueueToken> getQueue() {
        return queueService.getQueue(); }
}
