package patterns.strategy;

import util.Validations;

public class PercentageDiscountStrategy implements DiscountStrategy {
    private final double percentage;

    public PercentageDiscountStrategy(double percentage) {
        if (percentage < 0 || percentage > 100){
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        this.percentage = percentage;
    }
     @Override
    public double calculateDiscount(double subtotal){
        if (subtotal < 0){
            throw new IllegalArgumentException("Subtotal cannot be negative");
        }
        return subtotal*percentage/100;
     }

}
