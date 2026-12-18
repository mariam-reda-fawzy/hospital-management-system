package service;

import model.exceptions.InsufficientStockException;
import model.exceptions.MedicationNotFoundException;
import model.pharmacy.Inventory;
import model.pharmacy.Medication;
import model.pharmacy.StockStatus;
import repository.MedicationRepository;
import util.IdGenerator;
import util.Validations;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PharmacyService {

    private static final String PREFIX = "MED";

    private final MedicationRepository medicationRepository;
    private final Inventory inventory;
    private final IdGenerator idGenerator;

    public PharmacyService(MedicationRepository medicationRepository, Inventory inventory, IdGenerator idGenerator) {
        if (medicationRepository == null){
            throw new IllegalArgumentException("Medication repository can't be null");
        }
        this.medicationRepository = medicationRepository;

        if(inventory == null){
            throw new IllegalArgumentException("Inventory can't be null");
        }
        this.inventory = inventory;

        if(idGenerator == null) {
            throw new IllegalArgumentException("ID generator cannot be null");
        }
        this.idGenerator = idGenerator;
    }


    private String nameHandling (String name) {
        return name.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    public boolean isMedicationExist (String name) {
        Validations.validateNotBlank(name, "Medication Name");
        String wanted = nameHandling(name);
        for (Medication m : medicationRepository.findAll()) {
            if (nameHandling(m.getMedicineName()).equals(wanted)) {
                return true;
            }
        }
        return false;
    }

    public String addMedication(String name, String category, int reorderLevel, double unitPrice) {
        Validations.validateNotBlank(name, "Medication Name");
        Validations.validateNotBlank(category, "Category");
        Validations.validateNonNegative(reorderLevel, "Reorder level");
        Validations.validatePositiveDoubleNumbers(unitPrice, "Unit price");

        if (isMedicationExist(name)) {
            throw new IllegalArgumentException(
                    "A medication named '" + name.trim() + "' is already registered");
        }

        String id = idGenerator.nextId(PREFIX);
        Medication medication = new Medication(id, name.trim(), category.trim(), reorderLevel, unitPrice);
        medicationRepository.save(medication);
        return id;
    }


    private void requireRegistered(String medicationId) throws MedicationNotFoundException {
        Validations.validateNotBlank(medicationId, "Medication ID");
        if (!medicationRepository.existsById(medicationId)) {
            throw new MedicationNotFoundException("Medication " + medicationId + " is not registered");
        }
    }

    public void addStock(String medicationId, int quantity) throws MedicationNotFoundException {
        requireRegistered(medicationId);
        inventory.increase(medicationId, quantity);
    }

    public boolean checkAvailability(String medicationId, int quantity) {
        if (medicationId == null || medicationId.trim().isEmpty() || quantity <= 0) {
            return false;
        }
        return medicationRepository.existsById(medicationId)
                && inventory.getQuantity(medicationId) >= quantity;
    }

    public void dispense(String medicationId, int quantity)throws MedicationNotFoundException, InsufficientStockException {
        requireRegistered(medicationId);
        inventory.decrease(medicationId, quantity);
    }


    private StockStatus statusOf(Medication medication) {
        int quantity = inventory.getQuantity(medication.getId());
        if (quantity == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (quantity <= medication.getReorderLevel()) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.IN_STOCK;
    }

    public StockStatus getStockStatus(String medicationId) throws MedicationNotFoundException {
        requireRegistered(medicationId);
        Medication medication = medicationRepository.findById(medicationId).get();
        return statusOf(medication);
    }

    public List<Medication> getLowStockMedications() {
        List<Medication> result = new ArrayList<>();
        for (Medication m : medicationRepository.findAll()) {
            if (statusOf(m) != StockStatus.IN_STOCK) {
                result.add(m);
            }
        }
        return result;
    }
}