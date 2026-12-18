package people;

import java.time.LocalDate;

public class Validations {
    public static boolean isValidAge(int age) {
        return age >= 0 && age <= 120;
    }
    public static boolean isValidName(String name) {
        return name != null && name.trim().matches("[a-zA-Z ]+");
    }

    /** Letters, numbers and spaces only (no commas, dots, slashes or other symbols). */
    public static boolean isValidAddress(String address) {
        return address != null && address.trim().matches("[a-zA-Z0-9 ]+");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("01[0125][0-9]{8}");
    }

    public static boolean isValidDateOfBirth(LocalDate dateOfBirth)
    {
        return dateOfBirth != null && !dateOfBirth.isAfter(LocalDate.now());
    }
}
