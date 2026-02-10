package in.tgd.cardpayutil.pinblock;

import java.security.SecureRandom;

public class PinBlockUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    public static String createIso0(String pin, String pan) {
        // 1. Prepare PIN Field (16 hex chars / 8 bytes)
        // Format: 0 + L + PIN + F... (L is the length of the PIN)
        StringBuilder pinField = new StringBuilder("0" + pin.length() + pin);
        while (pinField.length() < 16) pinField.append("F");

        // 2. Prepare PAN Field (16 hex chars / 8 bytes)
        // Format: 0000 + 12 digits of PAN (excluding the check digit)
        String panPart = pan.substring(pan.length() - 13, pan.length() - 1);
        String panField = "0000" + panPart;

        // 3. XOR the fields
        String pinBlock = xorHex(pinField.toString(), panField);

        // --- LOGGING ---
        System.out.println("\n=== ISO-0 PIN BLOCK GENERATION ===");
        System.out.println("Input PIN:      " + pin);
        System.out.println("Input PAN:      " + pan);
        System.out.println("PIN Field:      " + pinField.toString());
        System.out.println("PAN Field:      " + panField);
        System.out.println("XOR Result:     " + pinBlock);
        System.out.println("===================================");

        return pinBlock;
    }

    public static String decodeIso0(String pinBlock, String pan) {
        // 1. Reconstruct the PAN Field (Must match the exact logic used in encoding)
        // Format: 0000 + 12 digits of PAN (excluding the check digit)
        String panPart = pan.substring(pan.length() - 13, pan.length() - 1);
        String panField = "0000" + panPart;

        // 2. XOR the PIN Block with the PAN Field to recover the PIN Field
        String recoveredPinField = xorHex(pinBlock, panField);

        // 3. Extract the PIN based on the ISO-0 structure (0 + L + PIN + F...)
        // recoveredPinField[0] is the format (0)
        // recoveredPinField[1] is the length (L)
        int pinLength = Character.digit(recoveredPinField.charAt(1), 16);
        String recoveredPin = recoveredPinField.substring(2, 2 + pinLength);

        // --- LOGGING ---
        System.out.println("\n=== ISO-0 PIN BLOCK DECODING ===");
        System.out.println("Input PIN Block: " + pinBlock);
        System.out.println("Input PAN:       " + pan);
        System.out.println("PAN Field:       " + panField);
        System.out.println("Recovered Field: " + recoveredPinField);
        System.out.println("Extracted PIN:   " + recoveredPin);
        System.out.println("================================");

        return recoveredPin;
    }

    /**
     * ISO 9564-1 Format 1
     * Formation: 1 + PIN Length + PIN + Random/Filler Padding
     */
    public static String createIso1(String pin) {
        // 1. Prepare Header: Format '1' + Length
        StringBuilder pinField = new StringBuilder("1" + Integer.toHexString(pin.length()) + pin);

        // 2. Padding with random hex values (standard for ISO 1)
        while (pinField.length() < 16) {
            pinField.append(Integer.toHexString((int) (Math.random() * 16)).toUpperCase());
        }

        String pinBlock = pinField.toString();

        // --- LOGGING ---
        System.out.println("\n=== ISO-1 PIN BLOCK GENERATION ===");
        System.out.println("Input PIN:      " + pin);
        System.out.println("Format Code:    1");
        System.out.println("PIN Length:     " + pin.length());
        System.out.println("Final Block:    " + pinBlock);
        System.out.println("===================================");

        return pinBlock;
    }

    public static String decodeIso1(String pinBlock) {
        // 1. Validation
        if (pinBlock == null || pinBlock.length() != 16) {
            throw new IllegalArgumentException("Invalid ISO-1 PIN block length.");
        }

        // 2. Check Format Code (Must be '1')
        if (pinBlock.charAt(0) != '1') {
            throw new IllegalArgumentException("Not a valid ISO-1 PIN block format.");
        }

        // 3. Extract Length (Position 1)
        int pinLength = Character.digit(pinBlock.charAt(1), 16);

        // 4. Extract PIN (Starting at Position 2)
        String recoveredPin = pinBlock.substring(2, 2 + pinLength);

        // --- LOGGING ---
        System.out.println("\n=== ISO-1 PIN BLOCK DECODING ===");
        System.out.println("Input Block:    " + pinBlock);
        System.out.println("Header (Fmt):   " + pinBlock.charAt(0));
        System.out.println("Header (Len):   " + pinLength);
        System.out.println("Extracted PIN:  " + recoveredPin);
        System.out.println("================================");

        return recoveredPin;
    }

    public static String xorHex(String a, String b) {
        char[] chars = new char[a.length()];
        for (int i = 0; i < a.length(); i++) {
            int val = Integer.parseInt(a.charAt(i) + "", 16) ^ Integer.parseInt(b.charAt(i) + "", 16);
            chars[i] = Integer.toHexString(val).toUpperCase().charAt(0);
        }
        return new String(chars);
    }

    public static String createIso4PinField(String pin) {
        int pinLen = pin.length();
        StringBuilder sb = new StringBuilder();

        // --- Part 1: First 16 Characters ---
        sb.append("4");                                 // Control digit (4)
        sb.append(Integer.toHexString(pinLen));         // PIN Length
        sb.append(pin);                                 // The actual PIN
        sb.append("A");                                 // Filler A (Required after PIN)

        // Fill the remainder of the FIRST 16 characters with 'F' or 'A' per specification
        // Most implementations use 'A' or 'F' to reach the 16-char boundary
        while (sb.length() < 16) {
            sb.append("A");
        }

        // --- Part 2: Next 16 Characters (Random) ---
        // Total length will reach 32 characters (16 bytes)
        while (sb.length() < 32) {
            sb.append(Integer.toHexString(RANDOM.nextInt(16)).toUpperCase());
        }

        return sb.toString();
    }
    /**
     * ISO 9564-1 Format 4 PAN Field
     * Formation:
     * 1. (PAN Length - 12) as a single hex digit
     * 2. PAN Length (2 hex digits)
     * 3. Full PAN
     * 4. Padding '0' to fill 32 chars
     */
    public static String createIso4PanField(String pan) {
        int panLen = pan.length();
        StringBuilder sb = new StringBuilder();

        // M-Value: Length of PAN - 12
        String mVal = String.valueOf(panLen - 12);
        sb.append(mVal);
        sb.append(pan);

        // Padding with zeros
        while (sb.length() < 32) {
            sb.append("0");
        }

        return sb.toString();
    }

    /**
     * To get the final PIN Block before AES encryption:
     * Result = PinField XOR PanField
     */
    public static String getIso4ClearBlock(String pin, String pan) {
        String pinField = createIso4PinField(pin);
        System.out.println("Pin Field :"+pinField);
        String panField = createIso4PanField(pan);
        System.out.println("Pan Field :"+panField);
        return xorHex(pinField, panField);
    }

    public static void main(String[] args) {
        String pan="5105105105105100";
        String pin = "1234";
        String f0PinBlock=createIso0(pin,pan);
        decodeIso0(f0PinBlock,pan);
        String f1PinBlock=createIso1(pin);
        decodeIso1(f1PinBlock);
        System.out.println(getIso4ClearBlock(pin,pan));
    }
}
