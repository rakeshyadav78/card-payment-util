package in.tgd.cardpayutil.console.menu;

public enum MainMenuOption {
    DUKPT(1, "DUKPT"),
    DATA_CIPHER_UTIL(2, "Data Cipher Util"),
    PINBLOCK_UTIL(3, "Pinblock Util"),
    DATA_CONVERSION_UTIL(4, "Data Conversion Util"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    MainMenuOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static MainMenuOption fromCode(int code) {
        for (MainMenuOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}
