package gui.integration;

import Appointment.integration.DoctorManagerAdapter;
import Appointment.integration.DoctorScheduleProvider;
import Appointment.model.Schedule;
import managers.DoctorManager;

/**
 * Adapter over the appointment module's own {@link DoctorManagerAdapter}: translates the
 * appointment module's "DOC-3" IDs into the people module's "DOC003" before the lookup.
 */
public class BridgedDoctorSchedule implements DoctorScheduleProvider {

    private final DoctorManagerAdapter inner;

    public BridgedDoctorSchedule(DoctorManager doctors) {
        this.inner = new DoctorManagerAdapter(doctors);
    }

    @Override
    public boolean isActiveDoctor(String doctorId) {
        return doctorId != null && inner.isActiveDoctor(IdBridge.toPeopleDoctor(doctorId));
    }

    @Override
    public Schedule getSchedule(String doctorId) {
        return doctorId == null ? null : inner.getSchedule(IdBridge.toPeopleDoctor(doctorId));
    }
}
