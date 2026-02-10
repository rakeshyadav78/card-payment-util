package in.tgd.cardpayutil.console.menu;

public enum DukptAesOption {

    BDK(1, "BDK"),
    IPEK(2, "IPEK"),
    BACK(9, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    DukptAesOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static DukptAesOption fromCode(int code) {
        for (DukptAesOption o : values()) {
            if (o.code == code) {
                return o;
            }
        }
        return null;
    }
}