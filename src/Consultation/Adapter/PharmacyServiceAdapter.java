package Consultation.Adapter;

import java.util.Objects;
import model.exceptions.InsufficientStockException;
import model.exceptions.MedicationNotFoundException;
import model.pharmacy.Inventory;
import service.PharmacyService;

public class PharmacyServiceAdapter implements PharmacyGateway{
    private final PharmacyService pharmacyService;
    private final Inventory inventory;

    public PharmacyServiceAdapter(PharmacyService pharmacyService, Inventory inventory) {
        this.pharmacyService = Objects.requireNonNull(pharmacyService, "Pharmacy Service is required!!!");
        this.inventory = Objects.requireNonNull(inventory, "Inventory is required!!!");
    }

    @Override
    public int getAvailableQuantity(String medicationId) throws MedicationNotFoundException {
        pharmacyService.getStockStatus(medicationId);
        return inventory.getQuantity(medicationId);
    }

    @Override
    public void dispense(String medicationId, int quantity) throws MedicationNotFoundException, InsufficientStockException {
        pharmacyService.dispense(medicationId, quantity);
    }
}
