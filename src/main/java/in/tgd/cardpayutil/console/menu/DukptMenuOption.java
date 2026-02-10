package in.tgd.cardpayutil.console.menu;

public enum DukptMenuOption {
    AES(1, "AES"),
    TDES(2, "TDES"),
    BACK(9, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    DukptMenuOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static DukptMenuOption fromCode(int code) {
        for (DukptMenuOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}