package ImageEX.ImageModel.Controller;

public enum ProcessingMode {
    INDIVIDUAL,
    CHAIN;

    public static ProcessingMode from(String value) {
        return ProcessingMode.valueOf(value.trim().toUpperCase());
    }
}