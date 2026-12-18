
import model.billing.*;
import model.exceptions.*;
import model.pharmacy.*;

import patterns.observer.*;
import patterns.strategy.*;

import people.*;
import repository.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("       HOSPITAL SYSTEM TESTING");
        System.out.println("======================================");

        // ==================================
        // 1. INITIALIZATION
        // ==================================

        System.out.println("\n========== INITIALIZATION ==========");

        // One shared ID generator for the services
        IdGenerator idGenerator = new IdGenerator();

        MedicationRepository medicationRepository =
                new MedicationRepository();

        InvoiceRepository invoiceRepository =
                new InvoiceRepository();

        Inventory inventory = new Inventory();

        PharmacyService pharmacyService =
                new PharmacyService(
                        medicationRepository,
                        inventory,
                        idGenerator
                );

        BillingService billingService =
                new BillingService(
                        invoiceRepository,
                        idGenerator
                );

        ReportService reportService =
                new ReportService(invoiceRepository);

        System.out.println("Services initialized successfully.");


        // ==================================
        // 2. ID GENERATOR TESTING
        // ==================================

        System.out.println("\n========== ID GENERATOR TESTING ==========");

        System.out.println(idGenerator.nextId("TEST"));
        System.out.println(idGenerator.nextId("TEST"));
        System.out.println(idGenerator.nextId("INV"));


        // ==================================
        // 3. PHARMACY TESTING
        // ==================================

        System.out.println("\n========== PHARMACY TESTING ==========");

        // Create medication
        String medicationId = pharmacyService.addMedication(
                "Panadol",
                "Painkiller",
                10,
                25.0
        );

        System.out.println("Medication ID: " + medicationId);

        // Test another medication
        String medicationId2 = pharmacyService.addMedication(
                "Augmentin",
                "Antibiotic",
                5,
                80.0
        );

        System.out.println("Medication ID: " + medicationId2);

        // Test medication repository
        System.out.println("Medication exists: "
                + medicationRepository.existsById(medicationId));

        System.out.println("Medication found: "
                + medicationRepository.findById(medicationId).isPresent());

        System.out.println("Total medications: "
                + medicationRepository.findAll().size());

        // Test medication details
        Medication medication =
                medicationRepository.findById(medicationId).orElseThrow();

        System.out.println("Medication details: " + medication);
        System.out.println("Medicine name: " + medication.getMedicineName());
        System.out.println("Unit price: " + medication.getUnitPrice());

        // Test medication setters
        medication.setUnitPrice(30.0);
        medication.setReorderLevel(12);

        System.out.println("Updated price: " + medication.getUnitPrice());
        System.out.println("Updated reorder level: "
                + medication.getReorderLevel());

        // Test StockStatus enum
        try {
            System.out.println("Stock status: "
                    + pharmacyService.getStockStatus(medicationId));

        } catch (MedicationNotFoundException e) {
            System.out.println(e.getMessage());
        }
        // Test medication existence
        System.out.println("Panadol exists: "
                + pharmacyService.isMedicationExist("Panadol"));

        System.out.println("Unknown medicine exists: "
                + pharmacyService.isMedicationExist("Unknown"));


        // ==================================
        // 4. OBSERVER PATTERN TESTING
        // ==================================

        System.out.println("\n========== OBSERVER TESTING ==========");

        ActivityLogObserver activityObserver =
                new ActivityLogObserver();

        LowStockAlertObserver lowStockObserver =
                new LowStockAlertObserver(medicationRepository);

        inventory.addObserver(activityObserver);
        inventory.addObserver(lowStockObserver);

        // Add stock
        try {
            pharmacyService.addStock(medicationId, 20);
            System.out.println("Stock added successfully.");
        } catch (MedicationNotFoundException e) {
            System.out.println(e.getMessage());
        }

        // Dispense medication to trigger low stock alert
        try {
            pharmacyService.dispense(medicationId, 9);
            System.out.println("Medication dispensed successfully.");
        } catch (MedicationNotFoundException |
                 InsufficientStockException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Current quantity: "
                + inventory.getQuantity(medicationId));

        try {
            System.out.println("Stock status: "
                    + pharmacyService.getStockStatus(medicationId));

        } catch (MedicationNotFoundException e) {
            System.out.println(e.getMessage());
        }
        // Test InventoryEvent directly
        InventoryEvent event = new InventoryEvent(
                medicationId,
                20,
                11,
                StockEventType.DISPENSED
        );

        System.out.println("Event medication ID: "
                + event.getMedicationId());

        System.out.println("Old quantity: " + event.getOldQuantity());
        System.out.println("New quantity: " + event.getNewQuantity());
        System.out.println("Event type: " + event.getEventType());

        // Test observer removal
        inventory.removeObserver(activityObserver);

        System.out.println("Activity observer removed.");

        // Test getAllQuantities
        System.out.println("All inventory quantities: "
                + inventory.getAllQuantities());

        // Test low stock medications
        System.out.println("Low stock medications: "
                + pharmacyService.getLowStockMedications());


        // ==================================
        // 5. STOCK EXCEPTION TESTING
        // ==================================

        System.out.println("\n========== STOCK EXCEPTION TESTING ==========");

        // Test insufficient stock
        try {
            pharmacyService.dispense(medicationId, 1000);
        } catch (InsufficientStockException e) {
            System.out.println("Expected exception: " + e.getMessage());
        } catch (MedicationNotFoundException e) {
            System.out.println(e.getMessage());
        }

        // Test medication not found
        try {
            pharmacyService.dispense("MED-9999", 1);
        } catch (MedicationNotFoundException e) {
            System.out.println("Expected exception: " + e.getMessage());
        } catch (InsufficientStockException e) {
            System.out.println(e.getMessage());
        }


        // ==================================
        // 6. STRATEGY PATTERN TESTING
        // ==================================

        System.out.println("\n========== STRATEGY TESTING ==========");

        double subtotal = 500.0;

        DiscountStrategy noDiscount =
                new NoDiscountStrategy();

        DiscountStrategy percentageDiscount =
                new PercentageDiscountStrategy(10);

        DiscountStrategy fixedDiscount =
                new FixedDiscountStrategy(50);

        System.out.println("No discount: "
                + noDiscount.calculateDiscount(subtotal));

        System.out.println("10% discount: "
                + percentageDiscount.calculateDiscount(subtotal));

        System.out.println("Fixed discount: "
                + fixedDiscount.calculateDiscount(subtotal));


        // ==================================
        // 7. BILLING TESTING
        // ==================================

        System.out.println("\n========== BILLING TESTING ==========");

        // Create first invoice
        Invoice invoice1 = billingService.createInvoice(
                "Ahmed Ali",
                "PAT-001"
        );

        System.out.println("Invoice created: " + invoice1.getId());

        // Add items
        billingService.addItemToInvoice(
                invoice1.getId(),
                new InvoiceItem("Panadol", 2, 100)
        );

        billingService.addItemToInvoice(
                invoice1.getId(),
                new InvoiceItem("Consultation", 1, 100)
        );

        System.out.println("Invoice subtotal: "
                + invoice1.getSubtotal());

        // Apply percentage discount
        billingService.applyDiscount(
                invoice1.getId(),
                new PercentageDiscountStrategy(10)
        );

        System.out.println("Discount: " + invoice1.getDiscount());
        System.out.println("Total: " + invoice1.getTotal());

        // Record payment - fully paid invoice
        billingService.recordPayment(
                invoice1.getId(),
                new Payment(
                        LocalDate.now(),
                        270,
                        PaymentMethod.CASH
                )
        );

        System.out.println("Paid amount: " + invoice1.getPaidAmount());
        System.out.println("Remaining: " + invoice1.getRemaining());
        System.out.println("Invoice status: " + invoice1.getStatus());


        // Create second invoice - partially paid
        Invoice invoice2 = billingService.createInvoice(
                "Mona Hassan",
                "PAT-002"
        );

        billingService.addItemToInvoice(
                invoice2.getId(),
                new InvoiceItem("Augmentin", 2, 150)
        );

        billingService.applyDiscount(
                invoice2.getId(),
                new FixedDiscountStrategy(50)
        );

        billingService.recordPayment(
                invoice2.getId(),
                new Payment(
                        LocalDate.now(),
                        100,
                        PaymentMethod.CARD
                )
        );

        System.out.println("Second invoice status: "
                + invoice2.getStatus());


        // Create third invoice - unpaid
        Invoice invoice3 = billingService.createInvoice(
                "Sara Mohamed",
                "PAT-003"
        );

        billingService.addItemToInvoice(
                invoice3.getId(),
                new InvoiceItem("Medical Service", 1, 80)
        );

        billingService.applyDiscount(
                invoice3.getId(),
                new NoDiscountStrategy()
        );

        System.out.println("Third invoice status: "
                + invoice3.getStatus());


        // ==================================
        // 8. INVOICE REPOSITORY TESTING
        // ==================================

        System.out.println("\n========== INVOICE REPOSITORY TESTING ==========");

        System.out.println("Invoice exists: "
                + invoiceRepository.existsById(invoice1.getId()));

        System.out.println("Invoice found: "
                + invoiceRepository.findById(invoice1.getId()).isPresent());

        System.out.println("Total invoices: "
                + invoiceRepository.findAll().size());

        System.out.println("Invoice patient: "
                + billingService.getInvoiceById(invoice1.getId())
                .getPatientName());


        // ==================================
        // 9. PAYMENT TESTING
        // ==================================

        System.out.println("\n========== PAYMENT TESTING ==========");

        Payment payment = new Payment(
                LocalDate.now(),
                50,
                PaymentMethod.CASH
        );

        System.out.println("Payment amount: " + payment.getMoneyPaid());
        System.out.println("Payment date: " + payment.getDate());
        System.out.println("Payment method: " + payment.getMethod());

        // Test payment exceeding remaining balance
        try {
            billingService.recordPayment(
                    invoice2.getId(),
                    new Payment(
                            LocalDate.now(),
                            10000,
                            PaymentMethod.CARD
                    )
            );
        } catch (IllegalArgumentException e) {
            System.out.println("Expected exception: " + e.getMessage());
        }


        // ==================================
        // 10. INVOICE ITEM TESTING
        // ==================================

        System.out.println("\n========== INVOICE ITEM TESTING ==========");

        InvoiceItem item = new InvoiceItem(
                "Test Medicine",
                3,
                20
        );

        System.out.println("Description: " + item.getDescription());
        System.out.println("Quantity: " + item.getQuantity());
        System.out.println("Unit price: " + item.getUnitPrice());
        System.out.println("Total amount: " + item.totalAmount());

        item.setDescription("Updated Medicine");

        System.out.println("Updated description: "
                + item.getDescription());


        // ==================================
        // 11. REPORT SERVICE TESTING
        // ==================================

        System.out.println("\n========== REPORT SERVICE TESTING ==========");

        System.out.println("Total invoices: "
                + reportService.getTotalInvoices());

        System.out.println("Total sales: "
                + reportService.getTotalSales());

        System.out.println("Total payments received: "
                + reportService.getTotalPaymentsReceived());

        System.out.println("Total outstanding balance: "
                + reportService.getTotalOutstandingBalance());

        System.out.println("Paid invoices: "
                + reportService.getPaidInvoices().size());

        System.out.println("Unpaid invoices: "
                + reportService.getUnpaidInvoices().size());

        System.out.println("Partially paid invoices: "
                + reportService.getPartiallyPaidInvoices().size());


        // ==================================
        // 12. VALIDATION TESTING
        // ==================================

        System.out.println("\n========== VALIDATION TESTING ==========");

        // Invalid medication
        try {
            new Medication(
                    "",
                    "Test",
                    "Category",
                    5,
                    20
            );
        } catch (IllegalArgumentException e) {
            System.out.println("Expected validation error: "
                    + e.getMessage());
        }

        // Invalid invoice item
        try {
            new InvoiceItem("Test", 0, 20);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected validation error: "
                    + e.getMessage());
        }

        // Invalid payment
        try {
            new Payment(
                    LocalDate.now(),
                    -100,
                    PaymentMethod.CASH
            );
        } catch (IllegalArgumentException e) {
            System.out.println("Expected validation error: "
                    + e.getMessage());
        }

        // Invalid ID prefix
        try {
            idGenerator.nextId(" ");
        } catch (IllegalArgumentException e) {
            System.out.println("Expected validation error: "
                    + e.getMessage());
        }


        // ==================================
        // 13. FINAL RESULTS
        // ==================================

        System.out.println("\n======================================");
        System.out.println("       TESTING COMPLETED");
        System.out.println("======================================");
    }
}
