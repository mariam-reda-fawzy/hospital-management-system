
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

    /** Accepts both file formats: a map keyed by ID (current) or a plain list (older files). */
    public void loadFromFile() {
        Object saved = FileManager.loadData("data/invoices.dat");
        java.util.Collection<?> values = saved instanceof Map<?, ?> map ? map.values()
                : saved instanceof java.util.Collection<?> list ? list : null;

        if (values != null) {
            invoices.clear();
            for (Object value : values) {
                if (value instanceof Invoice invoice) {
                    invoices.put(invoice.getId(), invoice);
                }
            }
        }
    }
}
