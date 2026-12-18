package gui;

import Appointment.Ids.IdGenerator;
import Appointment.facadePattern.AppointmentFacade;
import Appointment.model.Appointment;
import Appointment.repository.AppointmentRepository;
import Appointment.repository.QueueRepository;
import Appointment.service.AppointmentService;
import Appointment.service.QueueService;
import Consultation.Adapter.PharmacyServiceAdapter;
import Consultation.Model.Consultation;
import Consultation.Model.Prescription;
import Consultation.Repo.FileConsultationRepo;
import Consultation.Repo.MedicalRecordRepo;
import Consultation.Repo.ObjectFileStore;
import Consultation.Repo.PrescriptionRepo;
import Consultation.Service.ConsultationService;
import Consultation.Service.PrescriptionFulfillmentService;
import Consultation.Service.PrescriptionService;
import auth.AuthService;
import gui.dialogs.BaseDialog;
import gui.integration.BridgedDoctorSchedule;
import gui.integration.BridgedPatientValidator;
import gui.integration.IdBridge;
import managers.DepartmentManager;
import managers.DoctorManager;
import managers.HospitalDataPersistence;
import managers.PatientManager;
import model.billing.Invoice;
import model.pharmacy.Inventory;
import model.pharmacy.Medication;
import people.Department;
import people.Doctor;
import people.Patient;
import repository.InvoiceRepository;
import repository.MedicationRepository;
import service.BillingService;
import service.PharmacyService;
import service.ReportService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Composition root for the GUI: creates the existing backend objects once
 * and hands them to the screens. The GUI only talks to the backend through
 * these managers, services and facades.
 */
public final class AppContext {

    private static final Path CONSULTATIONS_FILE = Path.of("data/consultations.dat");
    private static final Path PRESCRIPTIONS_FILE = Path.of("data/prescriptions.dat");

    private final AuthService auth = new AuthService();

    private final PatientManager patients = PatientManager.getInstance();
    private final DoctorManager doctors = DoctorManager.getInstance();
    private final DepartmentManager departments = DepartmentManager.getInstance();

    private final util.IdGenerator idGenerator = new util.IdGenerator();
    private final MedicationRepository medications = new MedicationRepository();
    private final InvoiceRepository invoices = new InvoiceRepository();
    private final Inventory inventory = new Inventory();

    private final PharmacyService pharmacy = new PharmacyService(medications, inventory, idGenerator);
    private final BillingService billing = new BillingService(invoices, idGenerator);
    private final ReportService reports = new ReportService(invoices);

    // Appointments and queue (the module saves its own files on every change).
    private final AppointmentFacade appointments;

    // Consultations and prescriptions (the module saves its own files on every change).
    private final ConsultationService consultations;
    private final PrescriptionService prescriptions;
    private final PrescriptionFulfillmentService fulfillment;
    private final ObjectFileStore<Consultation> consultationStore = new ObjectFileStore<>(CONSULTATIONS_FILE);
    private final ObjectFileStore<Prescription> prescriptionStore = new ObjectFileStore<>(PRESCRIPTIONS_FILE);

    private final ActivityFeed activity = new ActivityFeed();

    private boolean autosave;

    public AppContext() {
        inventory.addObserver(new InventoryActivityBridge(medications, activity));
        try {
            IdGenerator sequences = new IdGenerator("data/id-sequences.properties");
            AppointmentService appointmentService = new AppointmentService(
                    new AppointmentRepository("data/appointments.dat", sequences),
                    new BridgedPatientValidator(patients),
                    new BridgedDoctorSchedule(doctors),
                    sequences);
            QueueService queueService = new QueueService(new QueueRepository("data/queue.dat"), appointmentService);
            appointments = new AppointmentFacade(appointmentService, queueService);
        } catch (IOException e) {
            throw new IllegalStateException("Could not open the appointment data files: " + e.getMessage(), e);
        }

        FileConsultationRepo consultationRepo = new FileConsultationRepo(CONSULTATIONS_FILE);
        PrescriptionRepo prescriptionRepo = new PrescriptionRepo(PRESCRIPTIONS_FILE);
        consultations = new ConsultationService(consultationRepo,
                new MedicalRecordRepo(Path.of("data/medical-records.dat")));
        prescriptions = new PrescriptionService(consultationRepo, prescriptionRepo);
        fulfillment = new PrescriptionFulfillmentService(prescriptionRepo,
                new PharmacyServiceAdapter(pharmacy, inventory));
        // Consultation and prescription IDs are chosen by the caller: continue after the saved ones.
        idGenerator.continueAfter("CON", allConsultations().stream().map(Consultation::getId).toList());
        idGenerator.continueAfter("RX", allPrescriptions().stream().map(Prescription::getId).toList());
    }

    // ------------------------------------------------------------ persistence

    /**
     * Loads everything saved in the data folder through the backend's own save/load code.
     *
     * @return true if saved data was found, false on a first run
     */
    public boolean load() {
        boolean found = HospitalDataPersistence.hasSavedData()
                || new File("data/medications.dat").exists()
                || new File("data/invoices.dat").exists();
        HospitalDataPersistence.loadAllData();
        medications.loadFromFile();
        invoices.loadFromFile();
        inventory.loadFromFile();
        // New medications and invoices must continue after the saved IDs, not restart at 0001.
        idGenerator.continueAfter("MED", medications.findAll().stream().map(Medication::getId).toList());
        idGenerator.continueAfter("INV", invoices.findAll().stream().map(Invoice::getId).toList());
        return found;
    }

    /** Writes every record to the data folder. */
    public void save() {
        HospitalDataPersistence.saveAllData();
        medications.saveToFile();
        invoices.saveToFile();
        inventory.saveToFile();
    }

    /**
     * Saves after every change: every confirmed form, every activity entry (removals,
     * activations...), every stock movement, and once more when the app exits.
     */
    public void enableAutosave() {
        if (autosave) {
            return;
        }
        autosave = true;
        BaseDialog.addCommitListener(this::save);
        activity.addListener(entry -> save());
        inventory.addObserver(event -> save());
        Runtime.getRuntime().addShutdownHook(new Thread(this::save, "save-on-exit"));
    }

    // ------------------------------------------------------------- services

    public AuthService auth() {
        return auth;
    }

    public PatientManager patients() {
        return patients;
    }

    public DoctorManager doctors() {
        return doctors;
    }

    public DepartmentManager departments() {
        return departments;
    }

    public MedicationRepository medications() {
        return medications;
    }

    public Inventory inventory() {
        return inventory;
    }

    public PharmacyService pharmacy() {
        return pharmacy;
    }

    public BillingService billing() {
        return billing;
    }

    public ReportService reports() {
        return reports;
    }

    public AppointmentFacade appointments() {
        return appointments;
    }

    public ConsultationService consultations() {
        return consultations;
    }

    public PrescriptionService prescriptions() {
        return prescriptions;
    }

    public PrescriptionFulfillmentService fulfillment() {
        return fulfillment;
    }

    public ActivityFeed activity() {
        return activity;
    }

    /** Next ID for a new record of the given kind, e.g. "CON" gives "CON-0004". */
    public String nextId(String prefix) {
        return idGenerator.nextId(prefix);
    }

    /**
     * Removes a patient from the directory.
     *
     * @throws IllegalStateException if the patient still has an unpaid or partially paid invoice
     */
    public void removePatient(Patient p) {
        if (p != null && !billing.getOutstandingInvoices(p.getId()).isEmpty()) {
            throw new IllegalStateException(p.getName() + " still has unpaid invoices and can't be removed.");
        }
        patients.removePatient(p);
    }

    // ------------------------------------------------------- lookups (any ID format)

    public Patient findPatient(String id) {
        try {
            return id == null ? null : patients.searchPatientById(IdBridge.toPeoplePatient(id));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public Doctor findDoctor(String id) {
        try {
            return id == null ? null : doctors.searchDoctorById(IdBridge.toPeopleDoctor(id));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public Department findDepartment(String id) {
        try {
            return id == null ? null : departments.searchDepartmentById(IdBridge.toPeopleDepartment(id));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public String patientName(String id) {
        Patient p = findPatient(id);
        return p == null ? "Unknown patient (" + id + ")" : p.getName();
    }

    public String doctorName(String id) {
        Doctor d = findDoctor(id);
        return d == null ? "Unknown doctor (" + id + ")" : "Dr. " + d.getName();
    }

    public String departmentName(String id) {
        Department d = findDepartment(id);
        return d == null ? "—" : d.getName();
    }

    public Appointment findAppointment(String id) {
        if (id == null) {
            return null;
        }
        for (Appointment a : appointments.getAppointments()) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    /** Every saved consultation, newest first (read through the module's own file store). */
    public List<Consultation> allConsultations() {
        try {
            List<Consultation> all = new ArrayList<>(consultationStore.readAll());
            all.sort(Comparator.comparing(Consultation::getCreatedAt).reversed());
            return all;
        } catch (IOException e) {
            return List.of();
        }
    }

    public Consultation findConsultation(String id) {
        try {
            return id == null ? null : consultationsRepoFind(id);
        } catch (IOException e) {
            return null;
        }
    }

    private Consultation consultationsRepoFind(String id) throws IOException {
        for (Consultation c : consultationStore.readAll()) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        return null;
    }

    /** The consultation opened for an appointment, if any. */
    public Consultation consultationForAppointment(String appointmentId) {
        for (Consultation c : allConsultations()) {
            if (c.getAppointmentId().equals(appointmentId)) {
                return c;
            }
        }
        return null;
    }

    /** Every saved prescription, newest first (read through the module's own file store). */
    public List<Prescription> allPrescriptions() {
        try {
            List<Prescription> all = new ArrayList<>(prescriptionStore.readAll());
            all.sort(Comparator.comparing(Prescription::getCreatedAt).reversed());
            return all;
        } catch (IOException e) {
            return List.of();
        }
    }
}
