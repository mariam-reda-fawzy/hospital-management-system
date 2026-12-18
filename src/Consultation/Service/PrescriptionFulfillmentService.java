package Consultation.Service;

import Consultation.Adapter.PharmacyGateway;
import Consultation.Model.Prescription;
import Consultation.Model.PrescriptionItem;
import Consultation.Model.PrescriptionStatus;
import Consultation.Repo.PrescriptionRepository;
import model.exceptions.InsufficientStockException;
import model.exceptions.MedicationNotFoundException;

import java.io.IOException;
import java.util.Objects;

public class PrescriptionFulfillmentService {
    private final PrescriptionRepository prescriptions;
    private final PharmacyGateway pharmacy;

    public PrescriptionFulfillmentService(
            PrescriptionRepository prescriptions,
            PharmacyGateway pharmacy) {
        this.prescriptions = Objects.requireNonNull(prescriptions);
        this.pharmacy = Objects.requireNonNull(pharmacy);
    }

    public synchronized PrescriptionStatus fulfill(Prescription prescription) throws IOException, MedicationNotFoundException, InsufficientStockException {
        if (prescription == null)
            throw new IllegalArgumentException("Prescription is required!!!");

        if (prescription.getItems().isEmpty())
            throw new IllegalArgumentException("Prescription must contain at least one item!!!");

        if (prescription.getStatus() != PrescriptionStatus.PENDING)
            throw new IllegalStateException("Only pending prescriptions can be fulfilled!!!");

        for (PrescriptionItem item : prescription.getItems()) {
            pharmacy.getAvailableQuantity(item.getMedicationId());
        }

        int totalRequested = 0;
        int totalDispensed = 0;

        for (PrescriptionItem item : prescription.getItems()) {
            int requested = item.getQuantity();
            int available = pharmacy.getAvailableQuantity(item.getMedicationId());
            int quantityToDispense = Math.min(requested, available);

            totalRequested += requested;

            if (quantityToDispense > 0) {
                pharmacy.dispense(item.getMedicationId(), quantityToDispense);
                totalDispensed += quantityToDispense;
            }
        }

        PrescriptionStatus newStatus;

        if (totalDispensed == totalRequested) {
            newStatus = PrescriptionStatus.FULFILLED;
        } else if (totalDispensed > 0) {
            newStatus = PrescriptionStatus.PARTIALLY_FULFILLED;
        } else {
            newStatus = PrescriptionStatus.REJECTED;
        }

        prescription.updateStatus(newStatus);
        prescriptions.save(prescription);

        return newStatus;
    }
}
