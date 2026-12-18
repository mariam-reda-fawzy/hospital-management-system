package Consultation.Decorator;

public abstract class ChargeDecorator implements Charge{
    protected final Charge wrapped;
    protected final double extra;

    protected ChargeDecorator(Charge wrapped, double extra) {
        if (wrapped == null || extra < 0 || !Double.isFinite(extra)) {
            throw new IllegalArgumentException("Invalid charge!!!");
        }

        this.wrapped = wrapped;
        this.extra = extra;
    }

    @Override
    public double total() {
        return wrapped.total() + extra;
    }
}