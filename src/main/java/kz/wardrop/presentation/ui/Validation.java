package kz.wardrop.presentation.ui;

public final class Validation {
    public static final String PHONE_REGEX = "\\+?\\d{10,15}";
    public static final String EMAIL_REGEX = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";

    private Validation() {
    }

    public static String required(String value, String fieldName) {
        return value == null || value.trim().isEmpty() ? "Поле «" + fieldName + "» не может быть пустым." : null;
    }

    public static Double parsePositive(String value) {
        try {
            double number = Double.parseDouble(value.trim().replace(',', '.').replace(" ", ""));
            return number > 0 ? number : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseNonNegativeInt(String value) {
        try {
            int number = Integer.parseInt(value.trim());
            return number >= 0 ? number : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String firstError(String... errors) {
        for (String error : errors) {
            if (error != null) {
                return error;
            }
        }
        return null;
    }
}
