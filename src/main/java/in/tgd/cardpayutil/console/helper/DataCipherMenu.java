package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.DataCipherOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;
import in.tgd.cardpayutil.dukpt.util.AesUtil;
import in.tgd.cardpayutil.dukpt.util.HexUtil;
import in.tgd.cardpayutil.dukpt.util.TDesUtil;


import java.util.Scanner;

public class DataCipherMenu implements ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    // --- Zero IV constants ---
    private static final byte[] ZERO_IV_8 = new byte[8];   // For TDES CBC
    private static final byte[] ZERO_IV_16 = new byte[16]; // For AES CBC

    @Override
    public void showMenu() {
        System.out.println("\n===== DATA CIPHER UTIL MENU =====");
        for (DataCipherOption option : DataCipherOption.values()) {
            System.out.println(option.code + ") " + option.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        DataCipherOption option = DataCipherOption.fromCode(choice);

        if (option == null) {
            System.out.println("Invalid option");
            showMenu();
            return;
        }

        switch (option) {
            case TDES_ENC_CBC -> encryptTdesCbc();
            case TDES_DEC_CBC -> decryptTdesCbc();
            case TDES_ENC_EBC -> encryptTdesEcb();
            case TDES_DEC_EBC -> decryptTdesEcb();
            case AES_ENC_CBC -> encryptAesCbc();
            case AES_DEC_CBC -> decryptAesCbc();
            case AES_ENC_EBC -> encryptAesEcb();
            case AES_DEC_EBC -> decryptAesEcb();
            case BACK -> MenuNavigator.goBack();
            case EXIT -> MenuNavigator.exit();
        }

        showMenu();
    }

    // --- TDES Methods ---

    private void encryptTdesCbc() {
        try {
            byte[] key = readHex32("Enter TDES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter data (multiple of 8 bytes): ");
            byte[] enc = TDesUtil.encryptCBC(data, key, ZERO_IV_8);
            System.out.println("Encrypted HEX: " + HexUtil.bytesToHex(enc));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void decryptTdesCbc() {
        try {
            byte[] key = readHex32("Enter TDES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter encrypted data (multiple of 8 bytes): ");
            byte[] dec = TDesUtil.decryptCBC(data, key, ZERO_IV_8);
            System.out.println("Decrypted HEX: " + HexUtil.bytesToHex(dec));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void encryptTdesEcb() {
        try {
            byte[] key = readHex32("Enter TDES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter data (multiple of 8 bytes): ");
            byte[] enc = TDesUtil.encryptECB(data, key);
            System.out.println("Encrypted HEX: " + HexUtil.bytesToHex(enc));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void decryptTdesEcb() {
        try {
            byte[] key = readHex32("Enter TDES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter encrypted data (multiple of 8 bytes): ");
            byte[] dec = TDesUtil.decryptECB(data, key);
            System.out.println("Decrypted HEX: " + HexUtil.bytesToHex(dec));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- AES Methods (128-bit key, 32 HEX) ---

    private void encryptAesCbc() {
        try {
            byte[] key = readHex32("Enter AES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter data (multiple of 16 bytes): ");
            byte[] enc = AesUtil.encryptCBC(data, key, ZERO_IV_16);
            System.out.println("Encrypted HEX: " + HexUtil.bytesToHex(enc));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void decryptAesCbc() {
        try {
            byte[] key = readHex32("Enter AES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter encrypted data (multiple of 16 bytes): ");
            byte[] dec = AesUtil.decryptCBC(data, key, ZERO_IV_16);
            System.out.println("Decrypted HEX: " + HexUtil.bytesToHex(dec));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void encryptAesEcb() {
        try {
            byte[] key = readHex32("Enter AES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter data (multiple of 16 bytes): ");
            byte[] enc = AesUtil.encryptECB(data, key);
            System.out.println("Encrypted HEX: " + HexUtil.bytesToHex(enc));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void decryptAesEcb() {
        try {
            byte[] key = readHex32("Enter AES key (32 HEX chars / 16 bytes): ");
            byte[] data = readStringBytes("Enter encrypted data (multiple of 16 bytes): ");
            byte[] dec = AesUtil.decryptECB(data, key);
            System.out.println("Decrypted HEX: " + HexUtil.bytesToHex(dec));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Input helpers ---

    private byte[] readHex32(String prompt) {
        System.out.print(prompt);
        String hex = new Scanner(System.in).nextLine().replaceAll("\\s+", "");
        if (hex.length() != 32) throw new IllegalArgumentException("Key must be exactly 32 HEX chars (16 bytes)");
        return HexUtil.hexToBytes(hex);
    }

    private byte[] readStringBytes(String prompt) {
        System.out.print(prompt);
        String input = new Scanner(System.in).nextLine();
        return HexUtil.hexToBytes(input);  // use raw bytes of original string
    }
}



