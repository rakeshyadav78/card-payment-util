package in.tgd.cardpayutil.console.helper;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;
import in.tgd.cardpayutil.console.menu.MainMenuOption;
import in.tgd.cardpayutil.console.navigator.MenuNavigator;

import java.util.Scanner;

public class MainMenu implements ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMenu() {
        System.out.println("\n========= MAIN MENU =========");
        for (MainMenuOption o : MainMenuOption.values()) {
            System.out.println(o.code + ") " + o.label);
        }
        System.out.print("Select option: ");
        handleSelection(scanner.nextInt());
    }

    @Override
    public void handleSelection(int choice) {
        MainMenuOption option = MainMenuOption.fromCode(choice);

        if (option == null) {
            System.out.println("Invalid selection");
            showMenu();
            return;
        }

        switch (option) {
            case DUKPT -> MenuNavigator.push(new DukptMenu());
            case DATA_CIPHER_UTIL -> MenuNavigator.push(new DataCipherMenu());
            case PINBLOCK_UTIL -> MenuNavigator.push(new PinblockMenu());
            case DATA_CONVERSION_UTIL -> MenuNavigator.push(new DataConversionMenu());
            case EXIT -> MenuNavigator.exit();
        }
    }
}
