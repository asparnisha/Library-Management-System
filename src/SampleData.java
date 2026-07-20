import exception.InvalidMemberException;
import model.Book;
import model.Member;
import service.BookService;
import service.MemberService;

/**
 * Seeds the application with sample books and members the very first
 * time it is run (when the data files are empty), so the project is
 * immediately demonstrable without manual data entry.
 */
public class SampleData {

    private SampleData() {
        // utility class - prevent instantiation
    }

    public static void seed(BookService bookService, MemberService memberService) {
        seedBooks(bookService);
        seedMembers(memberService);
    }

    private static void seedBooks(BookService bookService) {
        Book[] books = new Book[] {
                new Book(1, "9780134685991", "Effective Java", "Joshua Bloch", "Programming", "Addison-Wesley", 2018, 4),
                new Book(2, "9780596009205", "Head First Design Patterns", "Eric Freeman", "Programming", "O'Reilly", 2004, 3),
                new Book(3, "9780132350884", "Clean Code", "Robert C. Martin", "Programming", "Prentice Hall", 2008, 5),
                new Book(4, "9780201633610", "Design Patterns", "Erich Gamma", "Programming", "Addison-Wesley", 1994, 2),
                new Book(5, "9780262033848", "Introduction to Algorithms", "Thomas H. Cormen", "Computer Science", "MIT Press", 2009, 3),
                new Book(6, "9780131103627", "The C Programming Language", "Brian Kernighan", "Programming", "Prentice Hall", 1988, 4),
                new Book(7, "9780345391803", "The Hitchhiker's Guide to the Galaxy", "Douglas Adams", "Fiction", "Pan Books", 1979, 6),
                new Book(8, "9780061120084", "To Kill a Mockingbird", "Harper Lee", "Fiction", "J.B. Lippincott", 1960, 5),
                new Book(9, "9780141439518", "Pride and Prejudice", "Jane Austen", "Fiction", "T. Egerton", 1813, 4),
                new Book(10, "9780451524935", "1984", "George Orwell", "Fiction", "Secker & Warburg", 1949, 6),
                new Book(11, "9780072538632", "Operating System Concepts", "Abraham Silberschatz", "Computer Science", "Wiley", 2004, 3),
                new Book(12, "9780073523323", "Computer Networking", "James Kurose", "Computer Science", "Pearson", 2012, 2),
                new Book(13, "9780134494166", "Clean Architecture", "Robert C. Martin", "Programming", "Prentice Hall", 2017, 3),
                new Book(14, "9780596517748", "JavaScript: The Good Parts", "Douglas Crockford", "Programming", "O'Reilly", 2008, 4),
                new Book(15, "9780321751041", "The Art of Computer Programming", "Donald Knuth", "Computer Science", "Addison-Wesley", 2011, 2)
        };
        for (Book b : books) {
            try {
                bookService.addBook(b);
            } catch (IllegalArgumentException e) {
                // Book already exists (e.g. app restarted mid-seed) - safe to ignore
            }
        }
    }

    private static void seedMembers(MemberService memberService) {
        Member[] members = new Member[] {
                new Member(1, "Arjun Sharma", "arjun.sharma@example.com", "9876543210", "12 MG Road, Chennai", "pass123"),
                new Member(2, "Priya Nair", "priya.nair@example.com", "9876543211", "45 Anna Nagar, Chennai", "pass123"),
                new Member(3, "Rahul Verma", "rahul.verma@example.com", "9876543212", "7 Park Street, Kolkata", "pass123"),
                new Member(4, "Sneha Iyer", "sneha.iyer@example.com", "9876543213", "88 Brigade Road, Bangalore", "pass123"),
                new Member(5, "Karthik Raja", "karthik.raja@example.com", "9876543214", "23 T Nagar, Chennai", "pass123"),
                new Member(6, "Ananya Gupta", "ananya.gupta@example.com", "9876543215", "56 Sector 15, Noida", "pass123"),
                new Member(7, "Vikram Singh", "vikram.singh@example.com", "9876543216", "9 Civil Lines, Delhi", "pass123"),
                new Member(8, "Divya Menon", "divya.menon@example.com", "9876543217", "34 Marine Drive, Mumbai", "pass123"),
                new Member(9, "Aditya Kumar", "aditya.kumar@example.com", "9876543218", "17 Banjara Hills, Hyderabad", "pass123"),
                new Member(10, "Meera Pillai", "meera.pillai@example.com", "9876543219", "62 Koramangala, Bangalore", "pass123")
        };
        for (Member m : members) {
            try {
                memberService.addMember(m);
            } catch (InvalidMemberException e) {
                // Member already exists or failed validation - safe to ignore during seeding
            }
        }
    }
}
