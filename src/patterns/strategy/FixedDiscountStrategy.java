package patterns.strategy;

import util.Validations;

public class FixedDiscountStrategy implements DiscountStrategy {

    private final double discountAmount;

    public FixedDiscountStrategy(double discountAmount) {
        Validations.validatePositiveDoubleNumbers(discountAmount,"Discount amount");
        this.discountAmount = discountAmount;
    }

    @Override
    public double calculateDiscount(double subtotal){

        if (subtotal < 0){
            throw new IllegalArgumentException("Subtotal can't be negative");
        }
        if (discountAmount > subtotal){
            throw new IllegalArgumentException("Discount can't exceed the subtotal");
        }

        return discountAmount;

    }

}
