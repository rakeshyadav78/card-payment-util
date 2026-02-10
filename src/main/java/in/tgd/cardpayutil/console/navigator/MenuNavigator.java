package in.tgd.cardpayutil.console.navigator;

import in.tgd.cardpayutil.console.menu.ConsoleMenu;

import java.util.Stack;

public class MenuNavigator {
    private static final Stack<ConsoleMenu> stack = new Stack<>();

    public static void push(ConsoleMenu menu) {
        stack.push(menu);
        menu.showMenu();
    }

    public static void goBack() {
        if (!stack.isEmpty()) stack.pop();
        if (!stack.isEmpty()) stack.peek().showMenu();
        else System.exit(0);
    }

    public static void exit() {
        System.out.println("Exiting application...");
        System.exit(0);
    }
}
