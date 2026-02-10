package in.tgd.cardpayutil.console.menu;

public enum DukptAesSubOption {
    BDK1(1, "BDK-1 Keys"),
    BDK2(2, "BDK-2 Keys"),
    BACK(9, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    DukptAesSubOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static DukptAesSubOption fromCode(int code) {
        for (DukptAesSubOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}
