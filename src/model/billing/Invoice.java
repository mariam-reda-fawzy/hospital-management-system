package model.billing;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import util.Validations;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String patientName;
    private final String patientId;
    private final List<InvoiceItem>invoiceItems;
    private final List<Payment>payments;
    private double discount;
    private InvoiceStatus status;

    private void validateDiscount (double d){ //unique validation hansebo hena dlwa2ti
        if (d<0 || d > getSubtotal()-getPaidAmount()) {
            throw new IllegalArgumentException("Discount must be between zero and the subtotal");
        }
    }

    public Invoice(String id, String patientName, String patientId) {
        Validations.validateNotBlank(id, "Invoice ID");
        this.id=id;

        Validations.validateNotBlank(patientName, "Patient Name");
        this.patientName = patientName;

        Validations.validateNotBlank(patientId, "Patient ID");
        this.patientId = patientId;

        this.invoiceItems = new ArrayList<>();
        this.payments = new ArrayList<>();
        this.discount = 0;
        this.status = InvoiceStatus.UNPAID;
    }

    public String getId() {
        return id;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getPatientId() {
        return patientId;
    }

    public List<InvoiceItem> getInvoiceItem() {
        return Collections.unmodifiableList(invoiceItems);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public double getDiscount() {
        return discount;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setDiscount(double discount) {
        validateDiscount(discount);
        this.discount = discount;
        updateStatus();
    }

    public void addItem(InvoiceItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        invoiceItems.add(item);
        updateStatus();
    }
    public void addPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        if (payment.getMoneyPaid() > getRemaining()){
            throw new IllegalArgumentException("Payment can't exceed the remaining fees");
        }
        payments.add(payment);
        updateStatus();
    }
    public double getSubtotal() {
        double sum = 0;
        for (InvoiceItem item : invoiceItems) {
            sum += item.totalAmount();
        }
        return sum;
    }
    public double getTotal() {
        return getSubtotal() - discount;
    }
    public double getPaidAmount() {
        double sum = 0;
        for (Payment payment : payments) {
            sum += payment.getMoneyPaid();
        }
        return sum;
    }
    public double getRemaining() {
        return getTotal() - getPaidAmount();
    }
    private void updateStatus() {
        double paid = getPaidAmount();
        if (paid <= 0) {
            status = InvoiceStatus.UNPAID;
        } else if (getRemaining() <= 0.0001) {
            status = InvoiceStatus.PAID;
        } else {
            status = InvoiceStatus.PARTIALLY_PAID;
        }
    }
}
