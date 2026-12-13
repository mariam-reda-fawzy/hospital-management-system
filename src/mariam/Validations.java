package mariam;

import java.time.LocalDate;

public class Validations {
    public static boolean isValidAge(int age) {
        return age >= 0 && age <= 120;
    }
    public static boolean isValidName(String name) {
        return name != null && name.trim().matches("[a-zA-Z ]+");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("01[0125][0-9]{8}");
    }

    public static boolean isValidDateOfBirth(LocalDate dateOfBirth)
    {
        return dateOfBirth != null && !dateOfBirth.isAfter(LocalDate.now());
    }
}
