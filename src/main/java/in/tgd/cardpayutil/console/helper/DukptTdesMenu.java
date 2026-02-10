package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.DukptTdesOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;
import in.tgd.cardpayutil.dukpt.tdes.DukptTdes;
import in.tgd.cardpayutil.dukpt.util.HexUtil;
import in.tgd.cardpayutil.dukpt.util.KeyManager;

import java.util.Scanner;

public class DukptTdesMenu implements ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMenu() {
        System.out.println("\n===== DUKPT TDES =====");
        for (DukptTdesOption o : DukptTdesOption.values()) {
            System.out.println(o.code + ") " + o.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        DukptTdesOption option = DukptTdesOption.fromCode(choice);

        switch (option) {

            case BDK ->{
                boolean isValid = handleBDK();
                if (isValid) {
                    MenuNavigator.push(new DukptTdesSubMenu());
                } else {
                    showMenu();
                }
            }

            case IPEK ->{
                boolean isValid = handleIpek();
                if (isValid) {
                    MenuNavigator.push(new DukptTdesSubMenu());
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

            System.out.print("Enter KSN (20 HEX chars): ");
            String ksnHex = sc.nextLine().replaceAll("\\s+", "");
            if (ksnHex.length() != 20) throw new IllegalArgumentException("KSN must be 20 HEX chars");

            byte[] bdk = HexUtil.hexToBytes(bdkHex);
            byte[] ksn = HexUtil.hexToBytes(ksnHex);

            // Derive IPEK
            String ipekHex = DukptTdes.deriveIPEK(bdk, ksn);

            // Store in KeyManager
            KeyManager.getInstance().putTDESSet(KeyManager.TDES,bdkHex,ipekHex,ksnHex);

            System.out.println("BDK & KSN validated and IPEK derived successfully.");
//            System.out.println("IPEK: " + ipekHex);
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

            System.out.print("Enter KSN (20 HEX chars): ");
            String ksnHex = sc.nextLine().replaceAll("\\s+", "");
            if (ksnHex.length() != 20) throw new IllegalArgumentException("KSN must be 20 HEX chars");

            KeyManager.getInstance().put(KeyManager.TDES,KeyManager.IPEK,ipekHex);
            KeyManager.getInstance().put(KeyManager.TDES,KeyManager.KSN,ksnHex);


            System.out.println("BDK & KSN validated and IPEK derived successfully.");
            System.out.println("IPEK: " + ipekHex);

           return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            return false;
        }
    }
}
