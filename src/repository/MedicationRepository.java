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

    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        Map<String, Medication> saved =
                (Map<String, Medication>) FileManager.loadData("data/medications.dat");

        if (saved != null) {
            medications.clear();
            medications.putAll(saved);
        }
    }
}