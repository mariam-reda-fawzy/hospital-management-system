package Consultation.Adapter;
import model.exceptions.InsufficientStockException;
import model.exceptions.MedicationNotFoundException;

public interface PharmacyGateway {
    int getAvailableQuantity(String medicationId) throws MedicationNotFoundException;
    void dispense(String medicationId, int quantity) throws MedicationNotFoundException, InsufficientStockException;
}