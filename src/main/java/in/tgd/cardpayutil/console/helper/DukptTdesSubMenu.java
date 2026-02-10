package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.DukptTdesSubOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;
import in.tgd.cardpayutil.dukpt.tdes.DukptTdes;
import in.tgd.cardpayutil.dukpt.util.KeyManager;

import java.util.Scanner;

public class DukptTdesSubMenu implements ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMenu() {
        System.out.println("\n===== DUKPT TDES =====");
        for (DukptTdesSubOption o : DukptTdesSubOption.values()) {
            System.out.println(o.code + ") " + o.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        DukptTdesSubOption option = DukptTdesSubOption.fromCode(choice);

        switch (option) {
            case BDK1 -> handleBDK1();
            case BDK2 -> handleBDK2();
            case BACK -> MenuNavigator.goBack();
            case EXIT -> MenuNavigator.exit();
            default -> showMenu();
        }
        showMenu();

    }

    private void handleBDK2() {
        System.out.print("Enter number of keys: ");
        int count = scanner.nextInt();
        scanner.nextLine(); // consume newline
        if (count <= 0) {
            System.out.println("Invalid count");
            return;
        }

        String ipekHex = KeyManager.getInstance().get(KeyManager.TDES, KeyManager.IPEK);
        String iksn = KeyManager.getInstance().get(KeyManager.TDES, KeyManager.KSN);

        if (ipekHex == null || iksn == null) {
            System.out.println("IPEK or KSN not set. Please generate IPEK first.");
            return;
        }

        DukptTdes.generateBdk2Key(ipekHex, iksn, count);
    }

    private void handleBDK1() {
        System.out.print("Enter number of keys: ");
        int count = scanner.nextInt();
        scanner.nextLine(); // consume newline
        if (count <= 0) {
            System.out.println("Invalid count");
            return;
        }

        String ipekHex = KeyManager.getInstance().get(KeyManager.TDES, KeyManager.IPEK);
        String iksn = KeyManager.getInstance().get(KeyManager.TDES, KeyManager.KSN);

        if (ipekHex == null || iksn == null) {
            System.out.println("IPEK or KSN not set. Please generate IPEK first.");
            return;
        }

        DukptTdes.generateBdk1Key(ipekHex, iksn, count);
    }

}
