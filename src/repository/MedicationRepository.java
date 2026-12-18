package repository;

import managers.FileManager;
import model.pharmacy.Medication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class MedicationRepository {

    private final Map<String, Medication> medications = new HashMap<>();

    public void save(Medication medication) {
        if (medication == null) {
            throw new IllegalArgumentException("Medication cannot be null");
        }
        medications.put(medication.getId(), medication);
    }

    public Optional<Medication> findById(String id) {
        return Optional.ofNullable(medications.get(id));
    }

    public boolean existsById(String id) {
        return medications.containsKey(id);
    }

    public List<Medication> findAll() {
        return new ArrayList<>(medications.values());
    }

    public void saveToFile() {
        FileManager.saveData(medications, "data/medications.dat");
    }

    /** Accepts both file formats: a map keyed by ID (current) or a plain list (older files). */
    public void loadFromFile() {
        Object saved = FileManager.loadData("data/medications.dat");
        java.util.Collection<?> values = saved instanceof Map<?, ?> map ? map.values()
                : saved instanceof java.util.Collection<?> list ? list : null;

        if (values != null) {
            medications.clear();
            for (Object value : values) {
                if (value instanceof Medication medication) {
                    medications.put(medication.getId(), medication);
                }
            }
        }
    }
}