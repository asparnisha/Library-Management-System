package service;

import exception.BookNotAvailableException;
import exception.BookNotFoundException;
import exception.BorrowLimitExceededException;
import exception.MemberNotFoundException;
import model.Book;
import model.BorrowRecord;
import model.Member;
import storage.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for borrowing and returning books, and fine calculation.
 * Coordinates between BookService (copy counts) and MemberService (member checks).
 */
public class BorrowService {

    public static final int MAX_BOOKS_PER_MEMBER = 3;

    private final List<BorrowRecord> records;
    private final FileManager fileManager;
    private final BookService bookService;
    private final MemberService memberService;
    private int nextRecordId;

    public BorrowService(FileManager fileManager, BookService bookService, MemberService memberService) {
        this.fileManager = fileManager;
        this.bookService = bookService;
        this.memberService = memberService;
        this.records = new ArrayList<>(fileManager.loadBorrowRecords());
        this.nextRecordId = calculateNextRecordId();
    }

    private int calculateNextRecordId() {
        int max = 0;
        for (BorrowRecord r : records) {
            if (r.getRecordId() > max) {
                max = r.getRecordId();
            }
        }
        return max + 1;
    }

    public void saveRecords() {
        fileManager.saveBorrowRecords(records);
    }

    /**
     * Borrows a book for a member, applying all the business rules:
     *  - member and book must exist
     *  - book must have at least 1 available copy
     *  - member cannot already have this exact book borrowed and not returned
     *  - member cannot exceed MAX_BOOKS_PER_MEMBER currently-borrowed books
     */
    public BorrowRecord borrowBook(int memberId, int bookId)
            throws MemberNotFoundException, BookNotFoundException, BookNotAvailableException, BorrowLimitExceededException {

        Member member = memberService.getMemberById(memberId); // throws MemberNotFoundException
        Book book = bookService.getBookById(bookId);            // throws BookNotFoundException

        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException("\"" + book.getTitle() + "\" has no available copies right now.");
        }

        List<BorrowRecord> currentlyBorrowed = getActiveBorrowsForMember(memberId);

        for (BorrowRecord r : currentlyBorrowed) {
            if (r.getBookId() == bookId) {
                throw new BookNotAvailableException("You have already borrowed \"" + book.getTitle() + "\" and not returned it yet.");
            }
        }

        if (currentlyBorrowed.size() >= MAX_BOOKS_PER_MEMBER) {
            throw new BorrowLimitExceededException(
                    "Borrow limit reached. Members can borrow a maximum of " + MAX_BOOKS_PER_MEMBER + " books at a time.");
        }

        bookService.decreaseAvailableCopies(bookId);

        BorrowRecord record = new BorrowRecord(nextRecordId++, memberId, bookId, LocalDate.now());
        records.add(record);
        saveRecords();
        return record;
    }

    /**
     * Returns a book, calculates overdue fine (if any), and frees up a copy.
     * Returns the fine amount charged for this return.
     */
    public double returnBook(int memberId, int bookId) throws BookNotFoundException, InvalidReturnException {
        BorrowRecord target = null;
        for (BorrowRecord r : records) {
            if (r.getMemberId() == memberId && r.getBookId() == bookId && !r.isReturned()) {
                target = r;
                break;
            }
        }

        if (target == null) {
            throw new InvalidReturnException("No active borrow record found for this member and book.");
        }

        LocalDate today = LocalDate.now();
        target.setReturnDate(today);
        target.setReturned(true);

        long overdueDays = target.calculateOverdueDays();
        double fine = overdueDays * BorrowRecord.FINE_PER_DAY;
        target.setFine(fine);

        bookService.increaseAvailableCopies(bookId);
        saveRecords();

        return fine;
    }

    /** All records for a member that are still out (not yet returned). */
    public List<BorrowRecord> getActiveBorrowsForMember(int memberId) {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records) {
            if (r.getMemberId() == memberId && !r.isReturned()) {
                result.add(r);
            }
        }
        return result;
    }

    /** Full borrow history for a member (returned and not returned). */
    public List<BorrowRecord> getHistoryForMember(int memberId) {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records) {
            if (r.getMemberId() == memberId) {
                result.add(r);
            }
        }
        return result;
    }

    /** All currently borrowed (not yet returned) books, across all members - for Admin view. */
    public List<BorrowRecord> getAllActiveBorrows() {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records) {
            if (!r.isReturned()) {
                result.add(r);
            }
        }
        return result;
    }

    /** All records that are currently overdue (still out, past due date) - for Admin view. */
    public List<BorrowRecord> getOverdueRecords() {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records) {
            if (r.isOverdue()) {
                result.add(r);
            }
        }
        return result;
    }

    /** Total fines actually collected so far (from completed returns) - for Admin view. */
    public double getTotalFinesCollected() {
        double total = 0;
        for (BorrowRecord r : records) {
            if (r.isReturned()) {
                total += r.getFine();
            }
        }
        return total;
    }

    /**
     * Pending fine for a member: fine accrued on books still out and overdue,
     * calculated live (not yet charged since the book hasn't been returned).
     */
    public double getPendingFineForMember(int memberId) {
        double total = 0;
        for (BorrowRecord r : getActiveBorrowsForMember(memberId)) {
            total += r.calculateOverdueDays() * BorrowRecord.FINE_PER_DAY;
        }
        return total;
    }

    /**
     * Simple checked exception for an invalid return attempt.
     * Declared here (nested static class) to avoid an extra top-level file
     * for such a narrow, service-local case.
     */
    public static class InvalidReturnException extends Exception {
        public InvalidReturnException(String message) {
            super(message);
        }
    }
}
