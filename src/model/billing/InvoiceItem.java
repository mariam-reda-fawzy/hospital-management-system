package model.billing;

import util.Validations;

public class InvoiceItem {
    private String description;
    private int quantity;
    private double unitPrice;


    public InvoiceItem(String description, int quantity, double unitPrice) {

        Validations.validateNotBlank(description, "Description");
        this.description = description;

        Validations.validatePositive(quantity,"Quantity");
        this.quantity = quantity;

        Validations.validatePositiveDoubleNumbers(unitPrice, "Unit price");
        this.unitPrice = unitPrice;


    }

    public String getDescription() {
        return description;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setDescription(String description) {
        Validations.validateNotBlank(description, "Description");
        this.description = description;
    }

    public double totalAmount (){
        return unitPrice*quantity;
    }
}
