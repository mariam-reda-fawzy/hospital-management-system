package gui.integration;

import people.IdNumbers;

/**
 * The people module and the appointment module number records differently:
 * <pre>
 *   people module        appointment module
 *   P0007   (patient)    PAT-7
 *   DOC003  (doctor)     DOC-3
 *   D002    (department) DEP-2
 * </pre>
 * This class converts between the two so neither module has to change. Every method
 * accepts an ID in either format.
 */
public final class IdBridge {

    private IdBridge() {
    }

    // ----------------------------------------------------- to appointment IDs

    public static String toAppointmentPatient(String id) {
        return isAppointmentId(id, "PAT") ? id : "PAT-" + IdNumbers.suffix(id);
    }

    public static String toAppointmentDoctor(String id) {
        return isAppointmentId(id, "DOC") ? id : "DOC-" + IdNumbers.suffix(id);
    }

    public static String toAppointmentDepartment(String id) {
        return isAppointmentId(id, "DEP") ? id : "DEP-" + IdNumbers.suffix(id);
    }

    // --------------------------------------------------------- to people IDs

    public static String toPeoplePatient(String id) {
        return isAppointmentId(id, "PAT") ? String.format("P%04d", IdNumbers.suffix(id)) : id;
    }

    public static String toPeopleDoctor(String id) {
        return isAppointmentId(id, "DOC") ? String.format("DOC%03d", IdNumbers.suffix(id)) : id;
    }

    public static String toPeopleDepartment(String id) {
        return isAppointmentId(id, "DEP") ? String.format("D%03d", IdNumbers.suffix(id)) : id;
    }

    private static boolean isAppointmentId(String id, String prefix) {
        return id != null && id.startsWith(prefix + "-");
    }
}
