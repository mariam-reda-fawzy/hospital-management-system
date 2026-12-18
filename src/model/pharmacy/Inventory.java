package model.pharmacy;

import model.exceptions.InsufficientStockException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import patterns.observer.InventoryEvent;
import patterns.observer.InventoryObserver;
import patterns.observer.StockEventType;

import java.util.ArrayList;
import java.util.List;

import util.Validations;

public class Inventory implements Serializable {
    private static final long serialVersionUID = 1L;


    private final Map<String, Integer> stock;
    private transient List<InventoryObserver> observers = new ArrayList<>();


    public Inventory(Map<String, Integer> stock) {
        if (stock == null) {
            throw new IllegalArgumentException("Stock map cannot be null");
        }
        this.stock = new HashMap<>(stock);
    }

    public Inventory() {
        this.stock = new HashMap<>();
    }

    public Map<String, Integer> getAllQuantities() {
        return Collections.unmodifiableMap(stock);
    }

    public int getQuantity(String medicineId){
        Validations.validateNotBlank(medicineId, "Medication ID");
        return stock.getOrDefault(medicineId, 0);
    }

    public void increase (String medicineId, int quantity){
        Validations.validateNotBlank(medicineId, "Medication ID");
        Validations.validatePositive(quantity, "The quantity of the medicine");
        int available = getQuantity(medicineId);
        stock.put(medicineId, available + quantity);
        notifyObservers(new InventoryEvent(medicineId, available, available + quantity,
                StockEventType.STOCK_ADDED));
    }

    public void decrease (String medicineId, int quantity) throws InsufficientStockException{
        Validations.validateNotBlank(medicineId, "Medication ID");
        Validations.validatePositive(quantity, "The quantity of the medicine");
        int available = getQuantity(medicineId);
        if (quantity > available){
            throw new InsufficientStockException("Insufficient stock for " + medicineId + " the available quantity is " + available);
        }
        stock.put(medicineId, available - quantity);
        notifyObservers(new InventoryEvent(medicineId, available, available - quantity,
                StockEventType.DISPENSED));
    }

    public void addObserver(InventoryObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        observers.add(observer);
    }

    public void removeObserver(InventoryObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(InventoryEvent event) {
        for (InventoryObserver observer : observers) {
            observer.update(event);
        }
    }

    public void saveToFile() {
        managers.FileManager.saveData(new HashMap<>(stock), "data/inventory.dat");
    }

    /**
     * Replaces the current stock with the saved one. Loads into this same object, so
     * observers that are already registered keep working.
     */
    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        Object saved = managers.FileManager.loadData("data/inventory.dat");
        Map<String, Integer> quantities = null;
        if (saved instanceof Inventory inventory) {
            quantities = inventory.stock;
        } else if (saved instanceof Map<?, ?> map) {
            quantities = (Map<String, Integer>) map;
        }
        if (quantities != null) {
            stock.clear();
            stock.putAll(quantities);
        }
    }

    private void readObject(ObjectInputStream in)
            throws IOException, ClassNotFoundException {

        in.defaultReadObject();
        observers = new ArrayList<>();
    }

}
