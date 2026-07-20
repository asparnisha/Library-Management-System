import exception.*;
import model.Book;
import model.BorrowRecord;
import model.Member;
import service.BookService;
import service.BorrowService;
import service.MemberService;
import storage.FileManager;
import util.Menu;
import util.Validation;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point for the Library Management System console application.
 *
 * Run with:  java -cp out Main
 * (compile everything into "out" first - see README.md)
 */
public class Main {

    // Hardcoded admin credentials (no database, so this is kept simple on purpose)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private static final Scanner scanner = new Scanner(System.in);

    private static FileManager fileManager;
    private static BookService bookService;
    private static MemberService memberService;
    private static BorrowService borrowService;

    public static void main(String[] args) {
        fileManager = new FileManager();
        bookService = new BookService(fileManager);
        memberService = new MemberService(fileManager);
        borrowService = new BorrowService(fileManager, bookService, memberService);

        if (fileManager.isFirstRun()) {
            SampleData.seed(bookService, memberService);
            System.out.println("First run detected: sample books and members have been loaded.");
        }

        boolean running = true;
        while (running) {
            Menu.printMainMenu();
            int choice = readInt();
            switch (choice) {
                case 1:
                    adminLogin();
                    break;
                case 2:
                    memberLogin();
                    break;
                case 3:
                    running = false;
                    System.out.println("Thank you for using the Library Management System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
        scanner.close();
    }

    // ===================================================================
    //  ADMIN FLOW
    // ===================================================================

    private static void adminLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        if (!ADMIN_USERNAME.equals(username) || !ADMIN_PASSWORD.equals(password)) {
            System.out.println("Invalid admin credentials.");
            return;
        }

        System.out.println("Login successful. Welcome, Admin!");
        boolean adminSession = true;
        while (adminSession) {
            Menu.printAdminMenu();
            int choice = readInt();
            switch (choice) {
                case 1: adminAddBook(); break;
                case 2: adminViewBooks(); break;
                case 3: adminSearchBook(); break;
                case 4: adminUpdateBook(); break;
                case 5: adminDeleteBook(); break;
                case 6: adminAddMember(); break;
                case 7: adminViewMembers(); break;
                case 8: adminUpdateMember(); break;
                case 9: adminDeleteMember(); break;
                case 10: adminViewBorrowedBooks(); break;
                case 11: adminViewOverdueBooks(); break;
                case 12: adminViewFines(); break;
                case 13:
                    adminSession = false;
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void adminAddBook() {
        Menu.printHeader("Add Book");
        try {
            System.out.print("Book ID: ");
            int id = readInt();
            System.out.print("ISBN: ");
            String isbn = scanner.nextLine().trim();
            System.out.print("Title: ");
            String title = scanner.nextLine().trim();
            System.out.print("Author: ");
            String author = scanner.nextLine().trim();
            System.out.print("Category: ");
            String category = scanner.nextLine().trim();
            System.out.print("Publisher: ");
            String publisher = scanner.nextLine().trim();
            System.out.print("Year: ");
            int year = readInt();
            System.out.print("Total Copies: ");
            int copies = readInt();

            if (!Validation.isNonEmpty(title) || !Validation.isNonEmpty(author)) {
                System.out.println("Title and Author cannot be empty.");
                return;
            }
            if (!Validation.isValidYear(year)) {
                System.out.println("Invalid year.");
                return;
            }
            if (!Validation.isPositiveInteger(copies)) {
                System.out.println("Total copies must be a positive number.");
                return;
            }

            Book book = new Book(id, isbn, title, author, category, publisher, year, copies);
            bookService.addBook(book);
            System.out.println("Book added successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void adminViewBooks() {
        Menu.printHeader("All Books");
        printBooks(bookService.getAllBooks());
    }

    private static void adminSearchBook() {
        List<Book> results = performBookSearch();
        printBooks(results);
    }

    private static void adminUpdateBook() {
        Menu.printHeader("Update Book");
        try {
            System.out.print("Enter Book ID to update: ");
            int id = readInt();
            Book existing = bookService.searchBooks(id);
            System.out.println("Current details: " + existing);

            System.out.print("New Title (" + existing.getTitle() + "): ");
            String title = scanner.nextLine().trim();
            System.out.print("New Author (" + existing.getAuthor() + "): ");
            String author = scanner.nextLine().trim();
            System.out.print("New Category (" + existing.getCategory() + "): ");
            String category = scanner.nextLine().trim();
            System.out.print("New Total Copies (" + existing.getTotalCopies() + "): ");
            String copiesInput = scanner.nextLine().trim();

            Book updated = new Book(
                    existing.getBookId(),
                    existing.getIsbn(),
                    title.isEmpty() ? existing.getTitle() : title,
                    author.isEmpty() ? existing.getAuthor() : author,
                    category.isEmpty() ? existing.getCategory() : category,
                    existing.getPublisher(),
                    existing.getYear(),
                    copiesInput.isEmpty() ? existing.getTotalCopies() : Integer.parseInt(copiesInput),
                    existing.getAvailableCopies(),
                    existing.getStatus()
            );
            bookService.updateBook(updated);
            System.out.println("Book updated successfully.");
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error: Total copies must be a number.");
        }
    }

    private static void adminDeleteBook() {
        Menu.printHeader("Delete Book");
        System.out.print("Enter Book ID to delete: ");
        int id = readInt();
        try {
            bookService.deleteBook(id);
            System.out.println("Book deleted successfully.");
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void adminAddMember() {
        Menu.printHeader("Add Member");
        try {
            System.out.print("Member ID: ");
            int id = readInt();
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Phone (10 digits): ");
            String phone = scanner.nextLine().trim();
            System.out.print("Address: ");
            String address = scanner.nextLine().trim();
            System.out.print("Set a login password for this member: ");
            String password = scanner.nextLine().trim();

            Member member = new Member(id, name, email, phone, address, password);
            memberService.addMember(member);
            System.out.println("Member added successfully.");
        } catch (InvalidMemberException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void adminViewMembers() {
        Menu.printHeader("All Members");
        printMembers(memberService.getAllMembers());
    }

    private static void adminUpdateMember() {
        Menu.printHeader("Update Member");
        try {
            System.out.print("Enter Member ID to update: ");
            int id = readInt();
            Member existing = memberService.getMemberById(id);
            System.out.println("Current details: " + existing);

            System.out.print("New Name (" + existing.getName() + "): ");
            String name = scanner.nextLine().trim();
            System.out.print("New Email (" + existing.getEmail() + "): ");
            String email = scanner.nextLine().trim();
            System.out.print("New Phone (" + existing.getPhone() + "): ");
            String phone = scanner.nextLine().trim();
            System.out.print("New Address (" + existing.getAddress() + "): ");
            String address = scanner.nextLine().trim();

            Member updated = new Member(
                    existing.getMemberId(),
                    name.isEmpty() ? existing.getName() : name,
                    email.isEmpty() ? existing.getEmail() : email,
                    phone.isEmpty() ? existing.getPhone() : phone,
                    address.isEmpty() ? existing.getAddress() : address,
                    existing.getRegistrationDate(),
                    existing.getPassword()
            );
            memberService.updateMember(updated);
            System.out.println("Member updated successfully.");
        } catch (MemberNotFoundException | InvalidMemberException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void adminDeleteMember() {
        Menu.printHeader("Delete Member");
        System.out.print("Enter Member ID to delete: ");
        int id = readInt();
        try {
            memberService.deleteMember(id);
            System.out.println("Member deleted successfully.");
        } catch (MemberNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void adminViewBorrowedBooks() {
        Menu.printHeader("All Currently Borrowed Books");
        List<BorrowRecord> active = borrowService.getAllActiveBorrows();
        if (active.isEmpty()) {
            System.out.println("No books are currently borrowed.");
        } else {
            for (BorrowRecord r : active) {
                System.out.println(r);
            }
        }
    }

    private static void adminViewOverdueBooks() {
        Menu.printHeader("Overdue Books");
        List<BorrowRecord> overdue = borrowService.getOverdueRecords();
        if (overdue.isEmpty()) {
            System.out.println("No overdue books.");
        } else {
            for (BorrowRecord r : overdue) {
                System.out.println(r + " | Overdue days: " + r.calculateOverdueDays());
            }
        }
    }

    private static void adminViewFines() {
        Menu.printHeader("Fines Collected");
        System.out.printf("Total fines collected so far: Rs.%.2f%n", borrowService.getTotalFinesCollected());
    }

    // ===================================================================
    //  MEMBER FLOW
    // ===================================================================

    private static void memberLogin() {
        System.out.print("Member ID: ");
        int id = readInt();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Member member;
        try {
            member = memberService.login(id, password);
        } catch (InvalidMemberException e) {
            System.out.println("Login failed: " + e.getMessage());
            return;
        }

        System.out.println("Login successful. Welcome, " + member.getName() + "!");
        boolean memberSession = true;
        while (memberSession) {
            Menu.printMemberMenu();
            int choice = readInt();
            switch (choice) {
                case 1: memberViewBooks(); break;
                case 2: memberSearchBook(); break;
                case 3: memberBorrowBook(member); break;
                case 4: memberReturnBook(member); break;
                case 5: memberViewBorrowed(member); break;
                case 6: memberViewHistory(member); break;
                case 7: memberViewFine(member); break;
                case 8:
                    memberSession = false;
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void memberViewBooks() {
        Menu.printHeader("Available Books");
        printBooks(bookService.getAllBooks());
    }

    private static void memberSearchBook() {
        List<Book> results = performBookSearch();
        printBooks(results);
    }

    private static void memberBorrowBook(Member member) {
        Menu.printHeader("Borrow Book");
        System.out.print("Enter Book ID to borrow: ");
        int bookId = readInt();
        try {
            BorrowRecord record = borrowService.borrowBook(member.getMemberId(), bookId);
            System.out.println("Book borrowed successfully! Due date: " + record.getDueDate());
        } catch (MemberNotFoundException | BookNotFoundException | BookNotAvailableException
                | BorrowLimitExceededException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void memberReturnBook(Member member) {
        Menu.printHeader("Return Book");
        System.out.print("Enter Book ID to return: ");
        int bookId = readInt();
        try {
            double fine = borrowService.returnBook(member.getMemberId(), bookId);
            if (fine > 0) {
                System.out.printf("Book returned. This book was overdue - fine charged: Rs.%.2f%n", fine);
            } else {
                System.out.println("Book returned on time. No fine charged.");
            }
        } catch (BookNotFoundException | BorrowService.InvalidReturnException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void memberViewBorrowed(Member member) {
        Menu.printHeader("Your Currently Borrowed Books");
        List<BorrowRecord> active = borrowService.getActiveBorrowsForMember(member.getMemberId());
        if (active.isEmpty()) {
            System.out.println("You have no books currently borrowed.");
        } else {
            for (BorrowRecord r : active) {
                System.out.println(r);
            }
        }
    }

    private static void memberViewHistory(Member member) {
        Menu.printHeader("Your Borrowing History");
        List<BorrowRecord> history = borrowService.getHistoryForMember(member.getMemberId());
        if (history.isEmpty()) {
            System.out.println("You have no borrowing history yet.");
        } else {
            for (BorrowRecord r : history) {
                System.out.println(r);
            }
        }
    }

    private static void memberViewFine(Member member) {
        Menu.printHeader("Your Pending Fine");
        double fine = borrowService.getPendingFineForMember(member.getMemberId());
        System.out.printf("Pending fine on currently overdue books: Rs.%.2f%n", fine);
    }

    // ===================================================================
    //  SHARED HELPERS
    // ===================================================================

    private static List<Book> performBookSearch() {
        Menu.printSearchMenu();
        int choice = readInt();
        List<Book> results = new java.util.ArrayList<>();
        try {
            switch (choice) {
                case 1:
                    System.out.print("Enter Book ID: ");
                    int id = readInt();
                    results.add(bookService.searchBooks(id));
                    break;
                case 2:
                    System.out.print("Enter Title (or part of it): ");
                    results = bookService.searchBooks(scanner.nextLine().trim(), "title");
                    break;
                case 3:
                    System.out.print("Enter Author (or part of it): ");
                    results = bookService.searchBooks(scanner.nextLine().trim(), "author");
                    break;
                case 4:
                    System.out.print("Enter Category (or part of it): ");
                    results = bookService.searchBooks(scanner.nextLine().trim(), "category");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return results;
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        for (Book b : books) {
            System.out.println(b);
        }
    }

    private static void printMembers(List<Member> members) {
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }
        for (Member m : members) {
            System.out.println(m);
        }
    }

    /**
     * Reads an integer safely from the console, re-prompting on invalid input.
     * Centralizing this avoids crashing the whole app on a bad keystroke.
     */
    private static int readInt() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
