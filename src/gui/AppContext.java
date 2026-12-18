package gui;

import gui.dialogs.BaseDialog;
import managers.DepartmentManager;
import managers.HospitalDataPersistence;
import model.billing.Invoice;
import model.pharmacy.Medication;
import java.io.File;
import managers.DoctorManager;
import managers.PatientManager;
import model.pharmacy.Inventory;
import repository.InvoiceRepository;
import repository.MedicationRepository;
import service.BillingService;
import service.PharmacyService;
import service.ReportService;
import util.IdGenerator;

/**
 * Composition root for the GUI: creates the existing backend objects once
 * and hands them to the screens. The GUI only talks to the backend through
 * these managers and services.
 */
public final class AppContext {

    private final PatientManager patients = PatientManager.getInstance();
    private final DoctorManager doctors = DoctorManager.getInstance();
    private final DepartmentManager departments = DepartmentManager.getInstance();

    private final IdGenerator idGenerator = new IdGenerator();
    private final MedicationRepository medications = new MedicationRepository();
    private final InvoiceRepository invoices = new InvoiceRepository();
    private final Inventory inventory = new Inventory();

    private final PharmacyService pharmacy = new PharmacyService(medications, inventory, idGenerator);
    private final BillingService billing = new BillingService(invoices, idGenerator);
    private final ReportService reports = new ReportService(invoices);

    private final ActivityFeed activity = new ActivityFeed();

    private boolean autosave;

    public AppContext() {
        inventory.addObserver(new InventoryActivityBridge(medications, activity));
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

    public ActivityFeed activity() {
        return activity;
    }
}
