package in.tgd.cardpayutil.console.menu;

public enum DukptTdesSubOption {
    BDK1(1, "BDK-1 Keys"),
    BDK2(2, "BDK-2 Keys"),
    BACK(9, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    DukptTdesSubOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static DukptTdesSubOption fromCode(int code) {
        for (DukptTdesSubOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}
