
package patterns.observer;

import repository.MedicationRepository;
import model.pharmacy.Medication;

public class LowStockAlertObserver implements InventoryObserver {

    private final MedicationRepository medicationRepository;

    public LowStockAlertObserver(MedicationRepository medicationRepository) {
        if (medicationRepository == null) {
            throw new IllegalArgumentException("Medication repository is required");
        }

        this.medicationRepository = medicationRepository;
    }

    @Override
    public void update(InventoryEvent event) {

        Medication medication = medicationRepository
                .findById(event.getMedicationId())
                .orElse(null);

        if (medication == null) {
            return;
        }

        int newQuantity = event.getNewQuantity();
        int reorderLevel = medication.getReorderLevel();

        if (newQuantity == 0) {
            System.out.println(
                    "[ALERT] " + medication.getMedicineName() + " is OUT OF STOCK!"
            );
        }
        else if (newQuantity <= reorderLevel) {
            System.out.println(
                    "[ALERT] LOW STOCK: " + medication.getMedicineName()
                            + " - Remaining quantity: " + newQuantity
            );
        }
    }
}
