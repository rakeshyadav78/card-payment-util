package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.PinblockOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;
import in.tgd.cardpayutil.dukpt.util.AesUtil;
import in.tgd.cardpayutil.dukpt.util.HexUtil;
import in.tgd.cardpayutil.dukpt.util.TDesUtil;
import in.tgd.cardpayutil.pinblock.PinBlockUtil;

import java.util.Scanner;

public class PinblockMenu implements ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Validates if a string is a valid Hexadecimal string of specific length.
     *
     * @param hex            The string to validate
     * @param expectedLength 16 or 32
     * @return true if valid
     */
    public static boolean isValidHex(String hex, int expectedLength) {
        if (hex == null) return false;

        // 1. Check exact length
        if (hex.length() != expectedLength) {
            return false;
        }

        // 2. Check for Hexadecimal characters (0-9, A-F) using Regex
        // ^[0-9a-fA-F]+$ matches only hex characters from start to end
        return hex.matches("^[0-9a-fA-F]{" + expectedLength + "}$");
    }

    @Override
    public void showMenu() {
        System.out.println("\n===== PINBLOCK UTIL MENU =====");
        for (PinblockOption option : PinblockOption.values()) {
            System.out.println(option.code + ") " + option.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        PinblockOption option = PinblockOption.fromCode(choice);

        if (option == null) {
            System.out.println("Invalid option");
            showMenu();
            return;
        }

        switch (option) {

            case FORMAT_0_CLEAR_ENCODE -> {
                System.out.println("\n[Pinblock] Format-0 Clear Encode selected");
                format0ClearEncode();
                showMenu();
            }

            case FORMAT_0_CLEAR_DECODE -> {
                System.out.println("\n[Pinblock] Format-0 Clear Decode selected");
                format0ClearDecode();
                showMenu();
            }

            case FORMAT_1_CLEAR_ENCODE -> {
                System.out.println("\n[Pinblock] Format-1 Clear Encode selected");
                format1ClearEncode();
                showMenu();
            }

            case FORMAT_1_CLEAR_DECODE -> {
                System.out.println("\n[Pinblock] Format-1 Clear Decode selected");
                format1ClearDecode();
                showMenu();
            }

            case FORMAT_0_CIPHER_ENCODE -> {
                System.out.println("\n[Pinblock] Format-0 Cipher Encode selected");
                format0CipherEncode();
                showMenu();
            }

            case FORMAT_0_CIPHER_DECODE -> {
                System.out.println("\n[Pinblock] Format-0 Cipher Decode selected");
                format0CipherDecode();
                showMenu();
            }

            case FORMAT_1_CIPHER_ENCODE -> {
                System.out.println("\n[Pinblock] Format-1 Cipher Encode selected");
                format1CipherEncode();
                showMenu();
            }

            case FORMAT_1_CIPHER_DECODE -> {
                System.out.println("\n[Pinblock] Format-1 Cipher Decode selected");
                format1CipherDecode();
                showMenu();
            }

            case FORMAT_4_PAN_PIN_FIELD -> {
                System.out.println("\n[Pinblock] Format-4 PAN/PIN Field selected");
                format4PinPanField();
                showMenu();
            }

            case FORMAT_4_CIPHER_ENCODE -> {
                System.out.println("\n[Pinblock] Format-4 Cipher Encode selected");
                format4CipherEncode();
                showMenu();
            }

            case FORMAT_4_CIPHER_DECODE -> {
                System.out.println("\n[Pinblock] Format-4 Cipher Decode selected");
                format4CipherDecode();
                showMenu();
            }

            case BACK -> MenuNavigator.goBack();

            case EXIT -> MenuNavigator.exit();
        }
    }

    private void format4CipherEncode() {
        scanner.nextLine();
        System.out.print("Enter PAN (12-19 digits): ");
        String pan = scanner.nextLine().trim();
        if (!isValidPan(pan)) {
            System.out.println("Invalid Pan");
            return;
        }

        System.out.print("Enter PIN (4-6 digits): ");
        String pin = scanner.nextLine().trim();
        if (!isValidPin(pin)) {
            System.out.println("Invalid pin");
            return;
        }

        System.out.print("Enter PIN KEY (32 HEX): ");
        String pinKey = scanner.nextLine().trim();
        if (!isValidHex(pinKey, 32)) {
            System.out.println("Invalid PIN KEY");
        }
        try {
            String pinField = PinBlockUtil.createIso4PinField(pin);
            System.out.println("Pin Field :" + pinField);

            String panField = PinBlockUtil.createIso4PanField(pan);
            System.out.println("Pan Field :" + panField);

            byte[] blockAByte = AesUtil.encryptECB(HexUtil.hexToBytes(pinField), HexUtil.hexToBytes(pinKey));
            String blockAHex = HexUtil.bytesToHex(blockAByte);
            System.out.println("BLOCK-A :" + blockAHex);

            String blockb = PinBlockUtil.xorHex(panField, blockAHex);
            byte[] blockbByte = AesUtil.encryptECB(HexUtil.hexToBytes(blockb), HexUtil.hexToBytes(pinKey));
            System.out.println("Encrypted Pin Block :" + HexUtil.bytesToHex(blockbByte));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void format4CipherDecode() {
        scanner.nextLine();
        System.out.print("Enter PAN (12-19 digits): ");
        String pan = scanner.nextLine().trim();
        if (!isValidPan(pan)) {
            System.out.println("Invalid Pan");
            return;
        }

        System.out.print("Enter encrypted pinblock (32 HEX): ");
        String pinBlock = scanner.nextLine().trim();

        if (!isValidHex(pinBlock, 32)) {
            System.out.println("Invalid encrypted pinblock");
        }

        System.out.print("Enter PIN KEY (32 HEX): ");
        String pinKey = scanner.nextLine().trim();
        if (!isValidHex(pinKey, 32)) {
            System.out.println("Invalid PIN KEY");
        }
        try {

            String panField = PinBlockUtil.createIso4PanField(pan);
            System.out.println("Pan Field :" + panField);

            byte[] blockBByte = AesUtil.decryptECB(HexUtil.hexToBytes(pinBlock), HexUtil.hexToBytes(pinKey));
            String blockBHex = HexUtil.bytesToHex(blockBByte);
            System.out.println("BLOCK-B :" + blockBHex);

            String blockAenc = PinBlockUtil.xorHex(panField, blockBHex);
            byte[] clerPinField = AesUtil.decryptECB(HexUtil.hexToBytes(blockAenc), HexUtil.hexToBytes(pinKey));
            String clerPinFieldHex = HexUtil.bytesToHex(clerPinField);
            System.out.println("Pin Field :" + clerPinFieldHex);
            int pinLength = Integer.parseInt(clerPinFieldHex.substring(1, 2));
            String pin = clerPinFieldHex.substring(2, 2 + pinLength);
            System.out.println("Pin : " + pin);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void format4PinPanField() {
        scanner.nextLine();
        System.out.print("Enter PAN (12-19 digits): ");
        String pan = scanner.nextLine().trim();

        System.out.print("Enter PIN (4-6 digits): ");
        String pin = scanner.nextLine().trim();

        // Step 1: Validate lengths
        if (!isValidPan(pan)) {
            System.out.println("Invalid Pan");
            return;
        }

        if (!isValidPin(pin)) {
            System.out.println("Invalid pin");
            return;
        }
        PinBlockUtil.getIso4ClearBlock(pin, pan);

    }

    private void format1CipherDecode() {
        scanner.nextLine();
        System.out.print("Enter clear pinblock (16 HEX): ");
        String clearPinBlock = scanner.nextLine().trim();

        if (!isValidHex(clearPinBlock, 16)) {
            System.out.println("Invalid clear pinblock");
        }

        System.out.print("Enter PIN KEY (32 HEX): ");
        String pinKey = scanner.nextLine().trim();

        if (!isValidHex(pinKey, 32)) {
            System.out.println("Invalid PIN KEY");
        }


        try {
            byte[] clearPinBlockByte = TDesUtil.decryptECB(HexUtil.hexToBytes(clearPinBlock), HexUtil.hexToBytes(pinKey));
            PinBlockUtil.decodeIso1(HexUtil.bytesToHex(clearPinBlockByte));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void format1CipherEncode() {
        scanner.nextLine();

        System.out.print("Enter PIN (4-6 digits): ");
        String pin = scanner.nextLine().trim();

        if (!isValidPin(pin)) {
            System.out.println("Invalid pin");
            return;
        }

        System.out.print("Enter PIN KEY (32 HEX): ");
        String pinKey = scanner.nextLine().trim();
        if (!isValidHex(pinKey, 32)) {
            System.out.println("Invalid PIN KEY");
        }

        String clearPinBlock = PinBlockUtil.createIso1(pin);
        try {
            byte[] clearPinBlockByte = TDesUtil.encryptECB(HexUtil.hexToBytes(clearPinBlock), HexUtil.hexToBytes(pinKey));
            System.out.println("Encrypted PINBLOCK : " + HexUtil.bytesToHex(clearPinBlockByte));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void format0CipherEncode() {
        scanner.nextLine();
        System.out.print("Enter PAN (12-19 digits): ");
        String pan = scanner.nextLine().trim();

        System.out.print("Enter PIN (4-6 digits): ");
        String pin = scanner.nextLine().trim();

        // Step 1: Validate lengths
        if (!isValidPan(pan)) {
            System.out.println("Invalid Pan");
            return;
        }

        if (!isValidPin(pin)) {
            System.out.println("Invalid pin");
            return;
        }

        System.out.print("Enter PIN KEY (32 HEX): ");
        String pinKey = scanner.nextLine().trim();
        if (!isValidHex(pinKey, 32)) {
            System.out.println("Invalid PIN KEY");
        }

        String clearPinBlock = PinBlockUtil.createIso0(pin, pan);
        try {
            byte[] clearPinBlockByte = TDesUtil.encryptECB(HexUtil.hexToBytes(clearPinBlock), HexUtil.hexToBytes(pinKey));
            System.out.println("Encrypted PINBLOCK : " + HexUtil.bytesToHex(clearPinBlockByte));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void format0CipherDecode() {
        scanner.nextLine();
        System.out.print("Enter clear pinblock (16 HEX): ");
        String clearPinBlock = scanner.nextLine().trim();

        if (!isValidHex(clearPinBlock, 16)) {
            System.out.println("Invalid encrypted pinblock");
        }

        System.out.print("Enter PIN KEY (32 HEX): ");
        String pinKey = scanner.nextLine().trim();

        if (!isValidHex(pinKey, 32)) {
            System.out.println("Invalid PIN KEY");
        }

        System.out.print("Enter PAN (12-19 digits): ");
        String pan = scanner.nextLine().trim();

        if (!isValidPan(pan)) {
            System.out.println("Invalid Pan");
            return;
        }

        try {
            byte[] clearPinBlockByte = TDesUtil.decryptECB(HexUtil.hexToBytes(clearPinBlock), HexUtil.hexToBytes(pinKey));
            PinBlockUtil.decodeIso0(HexUtil.bytesToHex(clearPinBlockByte), pan);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void format1ClearDecode() {
        scanner.nextLine();
        System.out.print("Enter clear pinblock (16 HEX): ");
        String clearPinBlock = scanner.nextLine().trim();

        if (!isValidHex(clearPinBlock, 16)) {
            System.out.println("Invalid encrypted pinblock");
        }
        PinBlockUtil.decodeIso1(clearPinBlock);
    }

    private void format1ClearEncode() {
        scanner.nextLine();
        System.out.print("Enter PIN (4-6 digits): ");
        String pin = scanner.nextLine().trim();

        if (!isValidPin(pin)) {
            System.out.println("Invalid pin");
            return;
        }

        PinBlockUtil.createIso1(pin);

    }

    private void format0ClearDecode() {
        scanner.nextLine();
        System.out.print("Enter PAN (12-19 digits): ");
        String pan = scanner.nextLine().trim();

        if (!isValidPan(pan)) {
            System.out.println("Invalid Pan");
            return;
        }

        System.out.print("Enter clear pinblock (16 HEX): ");
        String clearPinBlock = scanner.nextLine().trim();

        if (!isValidHex(clearPinBlock, 16)) {
            System.out.println("Invalid clear pinblock");
        }
        PinBlockUtil.decodeIso0(clearPinBlock, pan);

    }

    private void format0ClearEncode() {
        try {
            scanner.nextLine();
            System.out.print("Enter PAN (12-19 digits): ");
            String pan = scanner.nextLine().trim();

            System.out.print("Enter PIN (4-6 digits): ");
            String pin = scanner.nextLine().trim();

            // Step 1: Validate lengths
            if (!isValidPan(pan)) {
                System.out.println("Invalid Pan");
                return;
            }

            if (!isValidPin(pin)) {
                System.out.println("Invalid pin");
                return;
            }

            // Step 2: Generate the ISO-0 Clear PIN Block
            String clearPinBlock = PinBlockUtil.createIso0(pin, pan);

            System.out.println("Success! Generated ISO-0 Block: " + clearPinBlock);

        } catch (IllegalArgumentException e) {
            System.err.println("Validation failed: " + e.getMessage());
            // Handle UI error or logging here
        }
    }

    private boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{4,6}");
    }

    private boolean isValidPan(String pan) {
        return pan != null && pan.matches("\\d{12,19}");
    }
}
