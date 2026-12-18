package Consultation.Decorator;

public class FollowUpCharge extends ChargeDecorator{
    public FollowUpCharge(Charge c, double fee) {
        super(c, fee);
    }

    @Override
    public String description() {
        return wrapped.description() + " + follow-up";
    }
}
