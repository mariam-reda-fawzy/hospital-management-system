package Consultation.Decorator;

public class LabTestCharge extends ChargeDecorator{
    public LabTestCharge(Charge c, double fee) {
        super(c, fee);
    }

    @Override
    public String description() {
        return wrapped.description() + " + lab test";
    }
}
