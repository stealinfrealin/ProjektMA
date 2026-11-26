package pl.projektma.model;

public class NbpCurrency extends Currency {

    private final String tableType;

    public NbpCurrency(
            String code,
            String name,
            String flag,
            String tableType
    ) {
        super(code, name, flag);

        this.tableType = tableType;
    }

    public String getTableType() {
        return tableType;
    }
}
