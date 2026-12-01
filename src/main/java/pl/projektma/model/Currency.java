package pl.projektma.model;

public class Currency {

    private final String code;
    private final String name;
    private final String flag;

    public Currency(String code, String name, String flag) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Kod waluty nie może być pusty.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nazwa waluty nie może być pusta.");
        }

        this.code = code.toUpperCase();
        this.name = name;
        this.flag = flag == null ? "?" : flag;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getFlag() {
        return flag;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
