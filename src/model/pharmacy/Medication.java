package model.pharmacy;

import util.Validations;

import java.io.Serializable;

public class Medication implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String medicineName;
    private String category;
    private int reorderLevel;
    private double unitPrice;


    public Medication(String id, String medicineName, String category, int reorderLevel, double unitPrice) {
        Validations.validateNotBlank(id, "Medication ID");
        this.id = id;

        Validations.validateNotBlank(medicineName, "Medication Name");
        this.medicineName = medicineName;

        Validations.validateNotBlank(category, "Category");
        this.category = category;

        Validations.validateNonNegative(reorderLevel, "Reorder level");
        this.reorderLevel = reorderLevel;

        Validations.validatePositiveDoubleNumbers(unitPrice, "Unit price");
        this.unitPrice = unitPrice;
    }

    public String getId() {
        return id;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getCategory() {
        return category;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        Validations.validatePositiveDoubleNumbers(unitPrice, "Unit price");
        this.unitPrice = unitPrice;
    }

    public void setReorderLevel(int reorderLevel) {
        Validations.validateNonNegative(reorderLevel, "Reorder level");
        this.reorderLevel = reorderLevel;
    }

    @Override
    public String toString() {
        return "Medication{id='" + id + "', medicineName='" + medicineName + "', category='" + category
                + "', reorderLevel=" + reorderLevel + ", unitPrice=" + unitPrice + "}";
    }
}

