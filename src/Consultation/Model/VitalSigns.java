package Consultation.Model;

import java.io.Serializable;

public class VitalSigns implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bloodPressure;
    private int heartRate, oxygenPercent;
    private double temperature;

    public VitalSigns(String bloodPressure, int heartRate, int oxygenPercent, double temperature) {
        setBloodPressure(bloodPressure);
        setHeartRate(heartRate);
        setOxygenPercent(oxygenPercent);
        setTemperature(temperature);
    }

    public void setBloodPressure(String bloodPressure) {
        if (bloodPressure == null || bloodPressure.isBlank())
            throw new IllegalArgumentException("Invalid Blood pressure!!!");
        this.bloodPressure = bloodPressure;
    }
    public void setHeartRate(int heartRate) {
        if (heartRate <= 0)
            throw new IllegalArgumentException("Heart rate must be positive!!!");
        this.heartRate = heartRate;
    }
    public void setOxygenPercent(int oxygenPercent) {
        if (oxygenPercent < 0 || oxygenPercent > 100)
            throw new IllegalArgumentException("Oxygen must be between 0 and 100!!!");
        this.oxygenPercent = oxygenPercent;
    }
    public void setTemperature(double temperature) {
        if (temperature <= 0)
            throw new IllegalArgumentException("Temperature must be positive!!!");
        this.temperature = temperature;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }
    public int getHeartRate() {
        return heartRate;
    }
    public int getOxygenPercent() {
        return oxygenPercent;
    }
    public double getTemperature() {
        return temperature;
    }
}
