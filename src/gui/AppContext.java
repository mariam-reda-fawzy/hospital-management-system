package gui;

import managers.DepartmentManager;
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

    public AppContext() {
        inventory.addObserver(new InventoryActivityBridge(medications, activity));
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
