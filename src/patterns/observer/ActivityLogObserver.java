package patterns.observer;

public class ActivityLogObserver implements InventoryObserver {
    @Override
    public void update(InventoryEvent event){
        System.out.println("Inventory Activity: " + event.getEventType() + " "
                + event.getMedicationId() + ": "
                + event.getOldQuantity() + " -> " + event.getNewQuantity());
    }
}
