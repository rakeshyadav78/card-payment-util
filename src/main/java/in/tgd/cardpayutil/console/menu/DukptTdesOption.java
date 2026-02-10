package in.tgd.cardpayutil.console.menu;

public enum DukptTdesOption {
    BDK(1, "BDK"),
    IPEK(2, "IPEK"),
    BACK(9, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    DukptTdesOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static DukptTdesOption fromCode(int code) {
        for (DukptTdesOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}
