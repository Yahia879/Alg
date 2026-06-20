package library;

import java.time.LocalDate;

public class BorrowRecord {
    private static int idCounter = 1;
    
    private int recordId;
    private String borrowerName;
    private boolean isGraduating;
    private String bookIsbn;
    private LocalDate borrowDate;
    private LocalDate expectedReturnDate;
    private boolean isReturned;

    public BorrowRecord(String borrowerName, boolean isGraduating, String bookIsbn, LocalDate borrowDate, LocalDate expectedReturnDate) {
        this.recordId = idCounter++;
        this.borrowerName = borrowerName;
        this.isGraduating = isGraduating;
        this.bookIsbn = bookIsbn;
        this.borrowDate = borrowDate;
        this.expectedReturnDate = expectedReturnDate;
        this.isReturned = false;
    }

    public int getRecordId() {
        return recordId;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public boolean isGraduating() {
        return isGraduating;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public boolean isReturned() {
        return isReturned;
    }

    public void setReturned(boolean returned) {
        isReturned = returned;
    }

    @Override
    public String toString() {
        return "BorrowRecord{" +
                "ID=" + recordId +
                ", Borrower='" + borrowerName + '\'' +
                ", Graduating=" + isGraduating +
                ", ISBN='" + bookIsbn + '\'' +
                ", BorrowDate=" + borrowDate +
                ", DueDate=" + expectedReturnDate +
                ", Status=" + (isReturned ? "Returned" : "Active") +
                '}';
    }
}
