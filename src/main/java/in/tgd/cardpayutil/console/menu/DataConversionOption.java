package in.tgd.cardpayutil.console.menu;

public enum DataConversionOption {

    HEX_TO_ASCII(1, "HEX TO ASCII"),
    ASCII_TO_HEX(2, "ASCII TO HEX"),
    HEX_TO_BINARY(3, "HEX TO BINARY"),
    BINARY_TO_HEX(4, "BINARY TO HEX"),
    DECIMAL_TO_HEX(5, "DECIMAL TO HEX"),
    BACK(99, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    DataConversionOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static DataConversionOption fromCode(int code) {
        for (DataConversionOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}
