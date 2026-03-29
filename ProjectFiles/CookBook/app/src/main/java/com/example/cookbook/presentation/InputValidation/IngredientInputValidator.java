package com.example.cookbook.presentation.InputValidation;
import com.example.cookbook.models.Unit;
import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.presentation.constants.ValidationMessages;

public class IngredientInputValidator {

    /**
     * Validates raw strings from the UI before they are converted to objects.
     */
    public static void validate(String name, String quantityStr, Unit unitSelection) {

        // 1. Name check
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException(ValidationMessages.INGREDIENT_NAME_EMPTY);
        }

        // 2. Unit selection check (Ensures the dropdown isn't on a "Select Unit" prompt)
        if (unitSelection == null) {
            throw new InvalidInputException(ValidationMessages.UNIT_REQUIRED + name);
        }

        // 3. Quantity check (The Double requirement)
        try {
            double qty = Double.parseDouble(quantityStr);
            if (qty <= 0) {
                throw new InvalidInputException(ValidationMessages.QTY_POSITIVE + name);
            }
            if (quantityStr.contains(".") && quantityStr.split("\\.")[1].length() > ValidationMessages.MAX_DECIMAL_PLACES) {
                throw new InvalidInputException(ValidationMessages.QTY_DECIMALS + name);
            }
        } catch (NumberFormatException e) {
            throw new InvalidInputException(ValidationMessages.QTY_INVALID + name);
        }
    }
}
