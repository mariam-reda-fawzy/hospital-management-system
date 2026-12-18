package Consultation.Model;

import java.io.Serializable;

public class PrescriptionItem implements Serializable{
    private final String medicationId;
    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final int quantity;
    private final String instructions;

    public PrescriptionItem(String medicationId, String medicationName, String dosage, String frequency,
                            int durationDays, int quantity, String instructions) {

        if (medicationId == null || medicationId.trim().isEmpty() || medicationName == null || medicationName.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Medication!!!");

        if (dosage == null || dosage.trim().isEmpty() || frequency == null || frequency.trim().isEmpty())
            throw new IllegalArgumentException("Dosage and frequency are required!!!");

        if (durationDays <= 0 || quantity <= 0)
            throw new IllegalArgumentException("Duration and quantity must be positive!!!");

        this.medicationId = medicationId;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.quantity = quantity;
        this.instructions = instructions == null ? "" : instructions;
    }


    public String getMedicationId() {
        return medicationId;
    }
    public String getMedicationName() {
        return medicationName;
    }
    public String getDosage() {
        return dosage;
    }
    public String getFrequency() {
        return frequency;
    }
    public int getDurationDays() {
        return durationDays;
    }
    public int getQuantity() {
        return quantity;
    }
    public String getInstructions() {
        return instructions;
    }
}
