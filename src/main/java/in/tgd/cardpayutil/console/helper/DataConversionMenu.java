package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.DataConversionOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;
import in.tgd.cardpayutil.dukpt.util.HexUtil;

import java.util.Scanner;

public class DataConversionMenu implements ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMenu() {
        System.out.println("\n===== DATA CONVERSION UTIL MENU =====");
        for (DataConversionOption option : DataConversionOption.values()) {
            System.out.println(option.code + ") " + option.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        DataConversionOption option = DataConversionOption.fromCode(choice);

        if (option == null) {
            System.out.println("Invalid option");
            showMenu();
            return;
        }

        switch (option) {
            case HEX_TO_ASCII -> hexToAscii();
            case ASCII_TO_HEX -> asciiToHex();
            case HEX_TO_BINARY -> hexToBinary();
            case BINARY_TO_HEX -> binaryToHex();
            case DECIMAL_TO_HEX -> decimalToHex();
            case BACK -> MenuNavigator.goBack();
            case EXIT -> MenuNavigator.exit();
        }

        showMenu();
    }

    private void hexToAscii() {
        byte[] hex = readHex("Enter HEX string: ");
        String ascii = new String(hex);
        System.out.println("ASCII: " + ascii);
    }

    private void asciiToHex() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter ASCII string: ");
        String ascii = sc.nextLine();
        System.out.println("HEX: " + HexUtil.bytesToHex(ascii.getBytes()));
    }

    private void hexToBinary() {
        byte[] hex = readHex("Enter HEX string: ");
        StringBuilder bin = new StringBuilder();
        for (byte b : hex) bin.append(String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0'));
        System.out.println("Binary: " + bin);
    }

    private void binaryToHex() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Binary string: ");
        String bin = sc.nextLine().replaceAll("\\s+", "");
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < bin.length(); i += 8) {
            String chunk = bin.substring(i, Math.min(i + 8, bin.length()));
            int val = Integer.parseInt(chunk, 2);
            hex.append(String.format("%02X", val));
        }
        System.out.println("HEX: " + hex);
    }

    private void decimalToHex() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Decimal string: ");
        String dec = sc.nextLine().replaceAll("\\s+", "");
        String hex = new java.math.BigInteger(dec).toString(16).toUpperCase();
        System.out.println("HEX: " + hex);
    }

    private byte[] readHex(String prompt) {
        System.out.print(prompt);
        String hex = new Scanner(System.in).nextLine().replaceAll("\\s+", "");
        return HexUtil.hexToBytes(hex);
    }
}
