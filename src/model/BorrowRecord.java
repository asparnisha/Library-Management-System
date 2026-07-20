package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a single borrow transaction linking a Member to a Book,
 * including due date, return date, and fine information.
 *
 * Demonstrates:
 *  - Encapsulation
 *  - java.time.LocalDate / ChronoUnit for date math
 */
public class BorrowRecord {

    public static final int BORROW_PERIOD_DAYS = 14;
    public static final double FINE_PER_DAY = 5.0;

    private int recordId;
    private int memberId;
    private int bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // null while the book is still out
    private double fine;
    private boolean returned;

    /**
     * Constructor used when a NEW borrow is created (no return info yet).
     */
    public BorrowRecord(int recordId, int memberId, int bookId, LocalDate borrowDate) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(BORROW_PERIOD_DAYS);
        this.returnDate = null;
        this.fine = 0.0;
        this.returned = false;
    }

    /**
     * Full constructor - used when reloading a record from file (may already
     * be returned, with a fine already calculated).
     */
    public BorrowRecord(int recordId, int memberId, int bookId, LocalDate borrowDate,
                         LocalDate dueDate, LocalDate returnDate, double fine, boolean returned) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.returned = returned;
    }

    // ----------------- Getters and Setters -----------------

    public int getRecordId() {
        return recordId;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getBookId() {
        return bookId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public double getFine() {
        return fine;
    }

    public void setFine(double fine) {
        this.fine = fine;
    }

    public boolean isReturned() {
        return returned;
    }

    public void setReturned(boolean returned) {
        this.returned = returned;
    }

    /**
     * True if the book is still out and today is past the due date.
     */
    public boolean isOverdue() {
        return !returned && LocalDate.now().isAfter(dueDate);
    }

    /**
     * Calculates how many days overdue this record currently is
     * (0 if not overdue). Uses today's date if not yet returned,
     * or the actual return date if it has been returned.
     */
    public long calculateOverdueDays() {
        LocalDate checkDate = returned ? returnDate : LocalDate.now();
        if (checkDate == null || !checkDate.isAfter(dueDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, checkDate);
    }

    /**
     * Converts this record into a single delimited line for file storage.
     */
    public String toFileString() {
        return recordId + "|" + memberId + "|" + bookId + "|" + borrowDate + "|" + dueDate + "|"
                + (returnDate == null ? "NULL" : returnDate) + "|" + fine + "|" + returned;
    }

    /**
     * Rebuilds a BorrowRecord object from a delimited file line.
     */
    public static BorrowRecord fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        LocalDate rDate = p[5].trim().equals("NULL") ? null : LocalDate.parse(p[5].trim());
        return new BorrowRecord(
                Integer.parseInt(p[0].trim()),
                Integer.parseInt(p[1].trim()),
                Integer.parseInt(p[2].trim()),
                LocalDate.parse(p[3].trim()),
                LocalDate.parse(p[4].trim()),
                rDate,
                Double.parseDouble(p[6].trim()),
                Boolean.parseBoolean(p[7].trim())
        );
    }

    @Override
    public String toString() {
        return String.format(
                "Record#%-4d | MemberID: %-5d | BookID: %-5d | Borrowed: %s | Due: %s | Returned: %s | Fine: Rs.%.2f",
                recordId, memberId, bookId, borrowDate, dueDate,
                (returned ? returnDate.toString() : "Not yet"), fine);
    }
}
