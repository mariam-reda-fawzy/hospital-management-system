
package service;

import model.billing.*;
import patterns.strategy.DiscountStrategy;
import repository.InvoiceRepository;
import util.IdGenerator;

import java.util.List;

public class BillingService {

    private final InvoiceRepository invoiceRepository;
    private final IdGenerator idGenerator;

    public BillingService(InvoiceRepository invoiceRepository,
                          IdGenerator idGenerator) {

        if (invoiceRepository == null || idGenerator == null) {
            throw new IllegalArgumentException(
                    "Dependencies cannot be null"
            );
        }

        this.invoiceRepository = invoiceRepository;
        this.idGenerator = idGenerator;
    }

    public Invoice createInvoice(String patientName, String patientId) {

        String id = idGenerator.nextId("INV");

        Invoice invoice = new Invoice(id, patientName, patientId);

        invoiceRepository.save(invoice);

        return invoice;
    }

    public void addItemToInvoice(String invoiceId, InvoiceItem item) {

        Invoice invoice = getInvoiceById(invoiceId);

        invoice.addItem(item);
    }

    public void applyDiscount(String invoiceId, DiscountStrategy strategy) {

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Discount strategy cannot be null"
            );
        }

        Invoice invoice = getInvoiceById(invoiceId);

        double discount = strategy.calculateDiscount(invoice.getSubtotal());

        invoice.setDiscount(discount);
    }

    public void recordPayment(String invoiceId, Payment payment) {

        Invoice invoice = getInvoiceById(invoiceId);

        invoice.addPayment(payment);
    }

    public Invoice getInvoiceById(String invoiceId) {

        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invoice not found")
                );
    }

    public List<Invoice> getAllInvoices() {

        return invoiceRepository.findAll();
    }

    /** The patient's unpaid and partially paid invoices that still have money owed on them. */
    public List<Invoice> getOutstandingInvoices(String patientId) {

        return invoiceRepository.findAll().stream()
                .filter(i -> i.getPatientId().equalsIgnoreCase(patientId))
                .filter(i -> i.getStatus() != InvoiceStatus.PAID)
                .filter(i -> i.getRemaining() > 0.0001)
                .toList();
    }
}
