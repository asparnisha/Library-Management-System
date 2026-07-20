package util;

/**
 * Static helper methods that print the various console menus.
 * Keeping this separate from Main.java keeps the entry point clean.
 */
public class Menu {

    private Menu() {
        // utility class - prevent instantiation
    }

    public static void printMainMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("      LIBRARY MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Admin Login");
        System.out.println("2. Member Login");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
    }

    public static void printAdminMenu() {
        System.out.println();
        System.out.println("---------------- ADMIN MENU ----------------");
        System.out.println(" 1. Add Book");
        System.out.println(" 2. View Books");
        System.out.println(" 3. Search Book");
        System.out.println(" 4. Update Book");
        System.out.println(" 5. Delete Book");
        System.out.println(" 6. Add Member");
        System.out.println(" 7. View Members");
        System.out.println(" 8. Update Member");
        System.out.println(" 9. Delete Member");
        System.out.println("10. View Borrowed Books");
        System.out.println("11. View Overdue Books");
        System.out.println("12. View Fines Collected");
        System.out.println("13. Logout");
        System.out.print("Enter your choice: ");
    }

    public static void printMemberMenu() {
        System.out.println();
        System.out.println("---------------- MEMBER MENU ----------------");
        System.out.println("1. View Available Books");
        System.out.println("2. Search Book");
        System.out.println("3. Borrow Book");
        System.out.println("4. Return Book");
        System.out.println("5. View Borrowed Books");
        System.out.println("6. View Borrow History");
        System.out.println("7. View Pending Fine");
        System.out.println("8. Logout");
        System.out.print("Enter your choice: ");
    }

    public static void printSearchMenu() {
        System.out.println();
        System.out.println("Search by:");
        System.out.println("1. Book ID");
        System.out.println("2. Title");
        System.out.println("3. Author");
        System.out.println("4. Category");
        System.out.print("Enter your choice: ");
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("---- " + title + " ----");
    }
}
