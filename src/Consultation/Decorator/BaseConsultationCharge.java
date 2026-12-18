package Consultation.Decorator;

public class BaseConsultationCharge implements Charge{
    private final double amount;

    public BaseConsultationCharge(double amount) {
        if (amount < 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException("Invalid Fee!!!");
        }

        this.amount = amount;
    }

    @Override
    public double total() {
        return amount;
    }

    @Override
    public String description() {
        return "Base consultation";
    }
}
