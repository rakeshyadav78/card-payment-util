package in.tgd.cardpayutil.console.menu;

public enum PinblockOption {

    FORMAT_0_CLEAR_ENCODE(1, "Format-0 Clear Encode"),
    FORMAT_0_CLEAR_DECODE(2, "Format-0 Clear Decode"),
    FORMAT_1_CLEAR_ENCODE(3, "Format-1 Clear Encode"),
    FORMAT_1_CLEAR_DECODE(4, "Format-1 Clear Decode"),
    FORMAT_0_CIPHER_ENCODE(5, "Format-0 Cipher Encode"),
    FORMAT_0_CIPHER_DECODE(6, "Format-0 Cipher Decode"),
    FORMAT_1_CIPHER_ENCODE(7, "Format-1 Cipher Encode"),
    FORMAT_1_CIPHER_DECODE(8, "Format-1 Cipher Decode"),
    FORMAT_4_PAN_PIN_FIELD(9, "Format-4 PAN/PIN Field"),
    FORMAT_4_CIPHER_ENCODE(10, "Format-4 Cipher Encode"),
    FORMAT_4_CIPHER_DECODE(11, "Format-4 Cipher Decode"),
    BACK(99, "Go Back"),
    EXIT(0, "Exit");

    public final int code;
    public final String label;

    PinblockOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static PinblockOption fromCode(int code) {
        for (PinblockOption o : values()) {
            if (o.code == code) return o;
        }
        return null;
    }
}
