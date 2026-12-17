package patterns.observer;

public class InventoryEvent {
    private final String medicationId;
    private final int oldQuantity;
    private final int newQuantity;
    private final StockEventType eventType;


    private void validateMedicationId(String s){
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Medication id is required");
        }
    }

    private void validateQuantity(int x){
        if (x < 0) {
            throw new IllegalArgumentException("Quantities cannot be negative");
        }
    }


    private void validateEventType(StockEventType x){
        if (x == null) {
            throw new IllegalArgumentException("Event type is required");
        }
    }


    public InventoryEvent(String medicationId, int oldQuantity, int newQuantity, StockEventType eventType) {
        validateMedicationId(medicationId);
        this.medicationId = medicationId;

        validateQuantity(oldQuantity);
        this.oldQuantity = oldQuantity;

        validateQuantity(newQuantity);
        this.newQuantity = newQuantity;

        validateEventType(eventType);
        this.eventType = eventType;
    }



    public String getMedicationId() {
        return medicationId;
    }

    public int getOldQuantity() {
        return oldQuantity;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public StockEventType getEventType() {
        return eventType;
    }
}
