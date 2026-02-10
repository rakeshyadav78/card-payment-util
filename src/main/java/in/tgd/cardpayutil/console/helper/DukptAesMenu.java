package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.DukptAesOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;
import in.tgd.cardpayutil.dukpt.aes.AesDukptKsnHandler;
import in.tgd.cardpayutil.dukpt.util.HexUtil;
import in.tgd.cardpayutil.dukpt.util.KeyManager;

import java.util.Scanner;

public class DukptAesMenu implements ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMenu() {
        System.out.println("\n===== DUKPT AES MENU =====");
        for (DukptAesOption option : DukptAesOption.values()) {
            System.out.println(option.code + ") " + option.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        DukptAesOption option = DukptAesOption.fromCode(choice);

        if (option == null) {
            System.out.println("Invalid option");
            showMenu();
            return;
        }

        switch (option) {

            case BDK ->{
                boolean isValid = handleBDK();
                if (isValid) {
                    MenuNavigator.push(new DukptAesSubMenu());
                } else {
                    showMenu();
                }
            }

            case IPEK ->{
                boolean isValid = handleIpek();
                if (isValid) {
                    MenuNavigator.push(new DukptAesSubMenu());
                } else {
                    showMenu();
                }
            }
            case BACK -> MenuNavigator.goBack();
            case EXIT -> MenuNavigator.exit();
            default -> showMenu();
        }
    }

    private boolean handleBDK() {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter BDK (32 HEX chars / 16 bytes): ");
            String bdkHex = sc.nextLine().replaceAll("\\s+", "");
            if (bdkHex.length() != 32) throw new IllegalArgumentException("BDK must be 32 HEX chars");

            System.out.print("Enter KSN (24 HEX chars): ");
            String ksnHex = sc.nextLine().replaceAll("\\s+", "");
            if (ksnHex.length() != 24) throw new IllegalArgumentException("KSN must be 20 HEX chars");

            byte[] bdk = HexUtil.hexToBytes(bdkHex);
            byte[] ksn = HexUtil.hexToBytes(ksnHex);

            // Derive IPEK
            String ipekHex = AesDukptKsnHandler.deriveIpek(bdkHex, ksnHex);

            // Store in KeyManager
            KeyManager.getInstance().putTDESSet(KeyManager.AES,bdkHex,ipekHex,ksnHex);

            System.out.println("BDK & KSN validated and IPEK derived successfully.");
            return true;


        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    private boolean handleIpek() {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter IPEK (32 HEX chars / 16 bytes): ");
            String ipekHex = sc.nextLine().replaceAll("\\s+", "");
            if (ipekHex.length() != 32) throw new IllegalArgumentException("IPEK must be 32 HEX chars");

            System.out.print("Enter KSN (24 HEX chars): ");
            String ksnHex = sc.nextLine().replaceAll("\\s+", "");
            if (ksnHex.length() != 24) throw new IllegalArgumentException("KSN must be 24 HEX chars");

            KeyManager.getInstance().put(KeyManager.AES,KeyManager.IPEK,ipekHex);
            KeyManager.getInstance().put(KeyManager.AES,KeyManager.KSN,ksnHex);


            System.out.println("BDK & KSN validated and IPEK derived successfully.");
            System.out.println("IPEK: " + ipekHex);

            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            return false;
        }
    }
}
