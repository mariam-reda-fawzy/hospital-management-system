package gui;

import model.pharmacy.Medication;
import patterns.observer.InventoryEvent;
import patterns.observer.InventoryObserver;
import patterns.observer.StockEventType;
import repository.MedicationRepository;

/**
 * Observer that turns inventory events from the backend into activity feed
 * entries, which the GUI then shows as notifications.
 */
public class InventoryActivityBridge implements InventoryObserver {

    private final MedicationRepository medications;
    private final ActivityFeed feed;

    public InventoryActivityBridge(MedicationRepository medications, ActivityFeed feed) {
        this.medications = medications;
        this.feed = feed;
    }

    @Override
    public void update(InventoryEvent event) {
        Medication medication = medications.findById(event.getMedicationId()).orElse(null);
        String name = medication == null ? event.getMedicationId() : medication.getMedicineName();
        int oldQty = event.getOldQuantity();
        int newQty = event.getNewQuantity();

        if (event.getEventType() == StockEventType.STOCK_ADDED) {
            feed.post("Stock received", name + ": " + oldQty + " → " + newQty + " units", ActivityFeed.Kind.SUCCESS);
        } else {
            feed.post("Medication dispensed", name + ": " + (oldQty - newQty) + " out, " + newQty + " left",
                    ActivityFeed.Kind.INFO);
            if (medication != null && newQty == 0) {
                feed.post(name + " is out of stock", "Reorder level is " + medication.getReorderLevel() + " units",
                        ActivityFeed.Kind.DANGER);
            } else if (medication != null && newQty <= medication.getReorderLevel()) {
                feed.post("Low stock: " + name, "Only " + newQty + " left (reorder at "
                        + medication.getReorderLevel() + ")", ActivityFeed.Kind.WARNING);
            }
        }
    }
}
