package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.DukptMenuOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;

import java.util.Scanner;

public class DukptMenu implements ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMenu() {
        System.out.println("\n========= DUKPT MENU =========");
        for (DukptMenuOption o : DukptMenuOption.values()) {
            System.out.println(o.code + ") " + o.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        DukptMenuOption option = DukptMenuOption.fromCode(choice);

        if (option == null) {
            showMenu();
            return;
        }

        switch (option) {
            case AES -> MenuNavigator.push(new DukptAesMenu());
            case TDES -> MenuNavigator.push(new DukptTdesMenu());
            case BACK -> MenuNavigator.goBack();
            case EXIT -> MenuNavigator.exit();
        }
    }
}
