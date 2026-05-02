package ImageEX.ImageModel.Controller;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum FilterType {
    GRAYSCALE,
    INVERT,
    BLUR,
    SHARPEN;

    // Parse + validate input (case-insensitive)
    public static FilterType from(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Filter cannot be null");
        }
        try {
            return FilterType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                "Invalid filter: " + value + ". Allowed: " + allowedValues()
            );
        }
    }

    // For UI/clients (e.g., Postman helper endpoint)
    public static List<String> allowedValues() {
        return Arrays.stream(values())
                .map(v -> v.name().toLowerCase())
                .collect(Collectors.toList());
    }
}