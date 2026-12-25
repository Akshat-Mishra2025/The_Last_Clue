package logic;

import exception.InvalidInputException;

public final class Validator {
    private Validator() { }

    public static String validateName(String raw) throws InvalidInputException {
        String name = raw == null ? "" : raw.trim();
        if (!name.matches("[A-Za-z0-9 ]{2,20}")) {
            throw new InvalidInputException("Name must be 2-20 letters, digits or spaces.");
        }
        return name;
    }
}
