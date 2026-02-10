package in.tgd.cardpayutil.console.menu;

public enum DataCipherOption {

    TDES_ENC_CBC(1, "TDES ENC CBC"),
    TDES_DEC_CBC(2, "TDES DEC CBC"),
    TDES_ENC_EBC(3, "TDES ENC EBC"),
    TDES_DEC_EBC(4, "TDES DEC EBC"),
    AES_ENC_CBC(5, "AES ENC CBC"),
    AES_DEC_CBC(6, "AES DEC CBC"),
    AES_ENC_EBC(7, "AES ENC EBC"),
    AES_DEC_EBC(8, "AES DEC EBC"),
    BACK(9, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    DataCipherOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static DataCipherOption fromCode(int code) {
        for (DataCipherOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}
