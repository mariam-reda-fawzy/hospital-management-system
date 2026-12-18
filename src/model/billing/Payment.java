package model.billing;

import java.io.Serializable;
import java.time.LocalDate;
import util.Validations;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double moneyPaid;
    private final LocalDate date;
    private final PaymentMethod method;


    private void validateMethod(PaymentMethod m) {
        if (m == null) {
            throw new IllegalArgumentException("Payment method is required");
        }
    }

    public Payment(LocalDate date, double moneyPaid, PaymentMethod method) {
        Validations.validateNotNullDate(date, "Payment");
        this.date = date;

        Validations.validatePositiveDoubleNumbers(moneyPaid, "Money paid");
        this.moneyPaid = moneyPaid;

        validateMethod(method);
        this.method = method;
    }

    public double getMoneyPaid() {
        return moneyPaid;
    }

    public LocalDate getDate() {
        return date;
    }

    public PaymentMethod getMethod() {
        return method;
    }

}
