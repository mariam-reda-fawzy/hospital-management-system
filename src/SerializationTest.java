import managers.FileManager;

import model.billing.*;
import model.pharmacy.*;

import Consultation.Model.*;
import Consultation.Repo.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import java.nio.file.Path;

public class SerializationTest {

    public static void main(String[] args) throws IOException {

        System.out.println("===== SERIALIZATION LOAD TEST =====");

        // =================================
        // 1. BILLING
        // =================================

        System.out.println("\n--- BILLING ---");

        ArrayList<Invoice> invoices =
                (ArrayList<Invoice>) FileManager.loadData("data/invoices.dat");

        if (invoices != null && !invoices.isEmpty()) {
            for (Invoice invoice : invoices) {
                System.out.println("Invoice ID: " + invoice.getId());
                System.out.println("Total: " + invoice.getTotal());
                System.out.println("Paid: " + invoice.getPaidAmount());
            }
        } else {
            System.out.println("No invoices found.");
        }


        // =================================
        // 2. PHARMACY
        // =================================

        System.out.println("\n--- PHARMACY ---");

        ArrayList<Medication> medications =
                (ArrayList<Medication>) FileManager.loadData("data/medications.dat");

        if (medications != null && !medications.isEmpty()) {
            for (Medication medication : medications) {
                System.out.println("Medication: "
                        + medication.getMedicineName());
            }
        } else {
            System.out.println("No medications found.");
        }

        Inventory inventory =
                (Inventory) FileManager.loadData("data/inventory.dat");

        if (inventory != null) {
            System.out.println("Inventory quantity: "
                    + inventory.getQuantity("MED001"));
        } else {
            System.out.println("No inventory found.");
        }


        // =================================
        // 3. CONSULTATION
        // =================================

        System.out.println("\n--- CONSULTATION ---");

        FileConsultationRepo consultationRepo =
                new FileConsultationRepo(
                        Path.of("data/consultations.dat")
                );

        Consultation consultation =
                consultationRepo.findById("CON001").orElse(null);

        if (consultation != null) {
            System.out.println("Consultation ID: "
                    + consultation.getId());

            System.out.println("Blood pressure: "
                    + consultation.getVitalSigns().getBloodPressure());
        } else {
            System.out.println("Consultation not found.");
        }


        // =================================
        // 4. MEDICAL RECORD
        // =================================

        System.out.println("\n--- MEDICAL RECORD ---");

        MedicalRecordRepo medicalRecordRepo =
                new MedicalRecordRepo(
                        Path.of("data/medical-records.dat")
                );

        MedicalRecord record =
                medicalRecordRepo.findByPatientId("P0001").orElse(null);

        if (record != null) {
            System.out.println("Patient ID: " + record.getPatientId());
            System.out.println("Consultations: "
                    + record.getConsultationIds());
        } else {
            System.out.println("Medical record not found.");
        }


        // =================================
        // 5. PRESCRIPTION
        // =================================

        System.out.println("\n--- PRESCRIPTION ---");

        PrescriptionRepo prescriptionRepo =
                new PrescriptionRepo(
                        Path.of("data/prescriptions.dat")
                );

        List<Prescription> prescriptions =
                prescriptionRepo.findByConsultationId("CON001");

        if (!prescriptions.isEmpty()) {
            for (Prescription prescription : prescriptions) {
                System.out.println("Prescription ID: "
                        + prescription.getId());

                System.out.println("Medication: "
                        + prescription.getItems().get(0).getMedicationName());
            }
        } else {
            System.out.println("No prescriptions found.");
        }

        System.out.println("\n===== LOAD TEST FINISHED =====");
    }
}