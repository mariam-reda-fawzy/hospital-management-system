package repository;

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
}