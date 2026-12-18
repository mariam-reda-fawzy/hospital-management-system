package util;

import java.time.LocalDate;

public class Validations {

    public static void validateNotBlank (String s, String fieldName){
        if (s == null || s.trim().isEmpty()){
            throw new IllegalArgumentException(fieldName + " can't be null or empty");
        }
    }

    public static void validatePositiveDoubleNumbers (double x, String fieldName){
        if (!Double.isFinite(x) || x <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive number");
        }
    }

    public static void validateNonNegative (int x, String fieldName){
        if (x < 0){
            throw new IllegalArgumentException(fieldName+ " can't be negative number");
        }
    }

    public static void validatePositive (int x, String fieldName){
        if (x<=0){
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
    }

    public static void validateNotNullDate(LocalDate d, String fieldName) {
        if (d == null) {
            throw new IllegalArgumentException(fieldName + " date is required");
        }
    }

}
