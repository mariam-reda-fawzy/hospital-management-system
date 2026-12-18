
package repository;

import managers.FileManager;
import model.billing.Invoice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InvoiceRepository {

    private final Map<String, Invoice> invoices = new HashMap<>();

    public void save(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null");
        }

        invoices.put(invoice.getId(), invoice);
    }

    public Optional<Invoice> findById(String id) {
        return Optional.ofNullable(invoices.get(id));
    }

    public boolean existsById(String id) {
        return invoices.containsKey(id);
    }

    public List<Invoice> findAll() {
        return List.copyOf(invoices.values());
    }

    public void saveToFile() {
        FileManager.saveData(invoices, "data/invoices.dat");
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        Map<String, Invoice> saved =
                (Map<String, Invoice>) FileManager.loadData("data/invoices.dat");

        if (saved != null) {
            invoices.clear();
            invoices.putAll(saved);
        }
    }
}
