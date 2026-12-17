
package service;

import model.billing.Invoice;
import model.billing.InvoiceStatus;
import repository.InvoiceRepository;

import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private final InvoiceRepository invoiceRepository;

    public ReportService(InvoiceRepository invoiceRepository) {

        if (invoiceRepository == null) {
            throw new IllegalArgumentException(
                    "Invoice repository cannot be null"
            );
        }

        this.invoiceRepository = invoiceRepository;
    }

    public int getTotalInvoices() {
        return invoiceRepository.findAll().size();
    }

    public double getTotalSales() {

        double total = 0;

        for (Invoice invoice : invoiceRepository.findAll()) {
            total += invoice.getTotal();
        }

        return total;
    }


    public double getTotalPaymentsReceived() {

        double total = 0;

        for (Invoice invoice : invoiceRepository.findAll()) {
            total += invoice.getPaidAmount();
        }

        return total;
    }

    public double getTotalOutstandingBalance() {

        double total = 0;

        for (Invoice invoice : invoiceRepository.findAll()) {
            total += invoice.getRemaining();
        }

        return total;
    }

    public List<Invoice> getInvoicesByStatus(InvoiceStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Invoice status cannot be null"
            );
        }

        List<Invoice> result = new ArrayList<>();

        for (Invoice invoice : invoiceRepository.findAll()) {

            if (invoice.getStatus() == status) {
                result.add(invoice);
            }
        }

        return result;
    }

    public List<Invoice> getPaidInvoices() {
        return getInvoicesByStatus(InvoiceStatus.PAID);
    }

    public List<Invoice> getUnpaidInvoices() {
        return getInvoicesByStatus(InvoiceStatus.UNPAID);
    }

    public List<Invoice> getPartiallyPaidInvoices() {
        return getInvoicesByStatus(InvoiceStatus.PARTIALLY_PAID);
    }
}
