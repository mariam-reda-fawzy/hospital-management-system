package gui;

/** Every module reachable from the navigation rail. */
public enum NavItem {
    DASHBOARD("Dashboard", "grid", Group.OVERVIEW, true),
    PATIENTS("Patients", "users", Group.CARE, true),
    DOCTORS("Doctors", "stethoscope", Group.CARE, true),
    APPOINTMENTS("Appointments", "calendar", Group.CARE, true),
    QUEUE("Patient Queue", "queue", Group.CARE, false),
    CONSULTATIONS("Consultations", "clipboard", Group.CARE, false),
    PHARMACY("Pharmacy", "pill", Group.OPERATIONS, true),
    BILLING("Billing", "receipt", Group.OPERATIONS, true),
    REPORTS("Reports", "chart", Group.OPERATIONS, true);

    public enum Group {
        OVERVIEW("Overview"), CARE("Care"), OPERATIONS("Operations");

        private final String label;

        Group(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private final String label;
    private final String icon;
    private final Group group;
    private final boolean connected;

    NavItem(String label, String icon, Group group, boolean connected) {
        this.label = label;
        this.icon = icon;
        this.group = group;
        this.connected = connected;
    }

    public String label() {
        return label;
    }

    public String icon() {
        return icon;
    }

    public Group group() {
        return group;
    }

    /** False while the module's backend is not implemented yet. */
    public boolean connected() {
        return connected;
    }
}
