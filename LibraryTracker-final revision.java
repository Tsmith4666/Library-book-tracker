import java.util.Scanner;

/**
 * Library Copy Tracker - final submission (Week 4).
 *
 * Tracks book copies and borrowing by student ID using arrays only (no database).
 *
 * All 9 core features plus the optional extension are implemented:
 *   1. Store up to 30 unique book IDs, total copies and available copies
 *   2. Display books and their available-copy counts
 *   3. Search a book by its ID
 *   4. Borrow a copy for a student ID when stock is available
 *   5. Store active borrow records in arrays with room for every copy
 *   6. Prevent any student from holding more than 3 active borrowed books
 *   7. Return a book only if that student has a matching active record
 *   8. Sort books by available copies; show totals available and borrowed
 *   9. Track borrow frequency per book and show the most frequently borrowed
 *   Optional: prevent a student from borrowing a second copy of a book already held
 */
public class LibraryTracker {

    // ---------- Constants ----------
    static final int MAX_BOOKS = 30;
    static final int MAX_PER_STUDENT = 3;
    static final int MAX_RECORDS = 300;   // active borrows can never exceed total copies (30 books x 10 copies)

    // ---------- Book arrays (parallel: index i is the same book in all four) ----------
    static int[] bookIds = new int[MAX_BOOKS];
    static int[] totalCopies = new int[MAX_BOOKS];
    static int[] availableCopies = new int[MAX_BOOKS];
    static int[] borrowCount = new int[MAX_BOOKS];   // lifetime borrows per book (used for the Week 4 report)
    static int bookCount = 0;

    // ---------- Active borrow records ----------
    static int[] recStudentIds = new int[MAX_RECORDS];
    static int[] recBookIds = new int[MAX_RECORDS];  // book ID is stored (not the index) so sorting later is safe
    static int recordCount = 0;

    static Scanner in = new Scanner(System.in);

    // =====================================================
    // Feature 1: add a book
    // =====================================================
    static boolean addBook(int id, int copies) {
        if (id <= 0) {
            System.out.println("Book ID must be a positive number.");
            return false;
        }
        if (bookCount >= MAX_BOOKS) {
            System.out.println("Library is full (maximum " + MAX_BOOKS + " books).");
            return false;
        }
        if (copies < 1) {
            System.out.println("Total copies must be at least 1.");
            return false;
        }
        if (findBookIndex(id) != -1) {
            System.out.println("Book ID " + id + " already exists.");
            return false;
        }
        if (sumTotalCopies() + copies > MAX_RECORDS) {
            System.out.println("Too many copies overall (limit " + MAX_RECORDS
                    + "); the borrow record arrays would overflow.");
            return false;
        }
        bookIds[bookCount] = id;
        totalCopies[bookCount] = copies;
        availableCopies[bookCount] = copies;
        borrowCount[bookCount] = 0;
        bookCount++;
        return true;
    }

    // =====================================================
    // Feature 2: display books
    // =====================================================
    static void displayBooks() {
        if (bookCount == 0) {
            System.out.println("No books stored yet.");
            return;
        }
        System.out.printf("%-10s %-8s %-10s%n", "Book ID", "Total", "Available");
        for (int i = 0; i < bookCount; i++) {
            System.out.printf("%-10d %-8d %-10d%n", bookIds[i], totalCopies[i], availableCopies[i]);
        }
    }

    // =====================================================
    // Feature 3: search by ID
    // =====================================================
    /** Linear search. Returns the array index of the book, or -1 if not found. */
    static int findBookIndex(int id) {
        for (int i = 0; i < bookCount; i++) {
            if (bookIds[i] == id) {
                return i;
            }
        }
        return -1;
    }

    static void searchBook(int id) {
        int idx = findBookIndex(id);
        if (idx == -1) {
            System.out.println("Book " + id + " not found.");
        } else {
            System.out.println("Book " + bookIds[idx] + ": total copies " + totalCopies[idx]
                    + ", available " + availableCopies[idx]);
        }
    }

    // =====================================================
    // Features 4 and 5: borrow a copy and store the record
    // =====================================================
    static boolean borrowBook(int studentId, int bookId) {
        if (studentId <= 0) {
            System.out.println("Student ID must be a positive number.");
            return false;
        }
        int idx = findBookIndex(bookId);
        if (idx == -1) {
            System.out.println("Book " + bookId + " not found.");
            return false;
        }
        if (hasActiveBorrow(studentId, bookId)) {
            System.out.println("Student " + studentId + " already holds a copy of book " + bookId + ".");
            return false;
        }
        if (availableCopies[idx] <= 0) {
            System.out.println("No copies of book " + bookId + " are available.");
            return false;
        }
        if (countActiveBorrows(studentId) >= MAX_PER_STUDENT) {
            System.out.println("Student " + studentId + " already has " + MAX_PER_STUDENT
                    + " borrowed books (the limit).");
            return false;
        }
        // Safety net: should never trigger because total copies are capped in addBook.
        if (recordCount >= MAX_RECORDS) {
            System.out.println("Borrow record storage is full.");
            return false;
        }

        availableCopies[idx]--;
        borrowCount[idx]++;
        recStudentIds[recordCount] = studentId;
        recBookIds[recordCount] = bookId;
        recordCount++;
        return true;
    }

    /** Optional extension: true if this student already holds a copy of this book. */
    static boolean hasActiveBorrow(int studentId, int bookId) {
        return findRecordIndex(studentId, bookId) != -1;
    }

    /** Feature 6: how many books this student currently holds. */
    static int countActiveBorrows(int studentId) {
        int count = 0;
        for (int i = 0; i < recordCount; i++) {
            if (recStudentIds[i] == studentId) {
                count++;
            }
        }
        return count;
    }

    // =====================================================
    // Feature 7: return a book
    // =====================================================
    /** Returns the index of the record matching both IDs, or -1 if there is none. */
    static int findRecordIndex(int studentId, int bookId) {
        for (int i = 0; i < recordCount; i++) {
            if (recStudentIds[i] == studentId && recBookIds[i] == bookId) {
                return i;
            }
        }
        return -1;
    }

    static boolean returnBook(int studentId, int bookId) {
        int rec = findRecordIndex(studentId, bookId);
        if (rec == -1) {
            System.out.println("Student " + studentId + " has no active borrow of book " + bookId + ".");
            return false;
        }
        // Remove the record by shifting later records one place left.
        for (int i = rec; i < recordCount - 1; i++) {
            recStudentIds[i] = recStudentIds[i + 1];
            recBookIds[i] = recBookIds[i + 1];
        }
        recordCount--;
        recStudentIds[recordCount] = 0;   // clear the now-unused last slot
        recBookIds[recordCount] = 0;

        int idx = findBookIndex(bookId);  // look up by ID: the index may have changed after a sort
        availableCopies[idx]++;
        return true;
    }

    // =====================================================
    // Feature 8: sort by available copies, and totals
    // =====================================================
    /** Selection sort, fewest available copies first. All four book arrays move together. */
    static void sortByAvailable() {
        for (int i = 0; i < bookCount - 1; i++) {
            int min = i;
            for (int j = i + 1; j < bookCount; j++) {
                if (availableCopies[j] < availableCopies[min]) {
                    min = j;
                }
            }
            if (min != i) {
                swapBooks(i, min);
            }
        }
    }

    static void swapBooks(int a, int b) {
        int t;
        t = bookIds[a];         bookIds[a] = bookIds[b];                 bookIds[b] = t;
        t = totalCopies[a];     totalCopies[a] = totalCopies[b];         totalCopies[b] = t;
        t = availableCopies[a]; availableCopies[a] = availableCopies[b]; availableCopies[b] = t;
        t = borrowCount[a];     borrowCount[a] = borrowCount[b];         borrowCount[b] = t;
    }

    static void showTotals() {
        int available = 0;
        int borrowed = 0;
        for (int i = 0; i < bookCount; i++) {
            available += availableCopies[i];
            borrowed += totalCopies[i] - availableCopies[i];
        }
        System.out.println("Total copies available: " + available);
        System.out.println("Total copies borrowed:  " + borrowed);
        if (borrowed != recordCount) {   // consistency check between the two sets of arrays
            System.out.println("WARNING: borrowed total (" + borrowed + ") does not match record count ("
                    + recordCount + ").");
        }
    }

    // =====================================================
    // Feature 9: borrow frequency
    // =====================================================
    /** Shows the book(s) with the highest lifetime borrow count; ties are all shown. */
    static void showMostBorrowed() {
        if (bookCount == 0) {
            System.out.println("No books stored yet.");
            return;
        }
        int max = 0;
        for (int i = 0; i < bookCount; i++) {
            if (borrowCount[i] > max) {
                max = borrowCount[i];
            }
        }
        if (max == 0) {
            System.out.println("No books have been borrowed yet.");
            return;
        }
        System.out.println("Most frequently borrowed (" + max + " borrows):");
        for (int i = 0; i < bookCount; i++) {
            if (borrowCount[i] == max) {
                System.out.println("  Book " + bookIds[i]);
            }
        }
    }

    /** Shows every active borrow record (demonstrates feature 5). */
    static void displayRecords() {
        if (recordCount == 0) {
            System.out.println("No active borrow records.");
            return;
        }
        System.out.printf("%-12s %-10s%n", "Student ID", "Book ID");
        for (int i = 0; i < recordCount; i++) {
            System.out.printf("%-12d %-10d%n", recStudentIds[i], recBookIds[i]);
        }
    }

    // ---------- Helpers ----------
    static int sumTotalCopies() {
        int sum = 0;
        for (int i = 0; i < bookCount; i++) {
            sum += totalCopies[i];
        }
        return sum;
    }

    /** Keeps asking until the user types a whole number. */
    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) {      // input ended (e.g. piped file): exit cleanly
                System.out.println();
                System.exit(0);
            }
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    static void printMenu() {
        System.out.println("\n=== Library Copy Tracker ===");
        System.out.println("1. Add book");
        System.out.println("2. Display books");
        System.out.println("3. Search book by ID");
        System.out.println("4. Borrow book");
        System.out.println("5. Return book");
        System.out.println("6. Sort books by available copies");
        System.out.println("7. Show totals");
        System.out.println("8. Display active borrow records");
        System.out.println("9. Show most borrowed book");
        System.out.println("0. Exit");
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = readInt("Choice: ");
            switch (choice) {
                case 1:
                    int id = readInt("Book ID: ");
                    int copies = readInt("Total copies: ");
                    if (addBook(id, copies)) {
                        System.out.println("Book added.");
                    }
                    break;
                case 2:
                    displayBooks();
                    break;
                case 3:
                    searchBook(readInt("Book ID: "));
                    break;
                case 4:
                    int studentId = readInt("Student ID: ");
                    int bookId = readInt("Book ID: ");
                    if (borrowBook(studentId, bookId)) {
                        System.out.println("Book " + bookId + " borrowed by student " + studentId + ".");
                    }
                    break;
                case 5:
                    int retStudent = readInt("Student ID: ");
                    int retBook = readInt("Book ID: ");
                    if (returnBook(retStudent, retBook)) {
                        System.out.println("Book " + retBook + " returned by student " + retStudent + ".");
                    }
                    break;
                case 6:
                    sortByAvailable();
                    System.out.println("Sorted (fewest available first):");
                    displayBooks();
                    break;
                case 7:
                    showTotals();
                    break;
                case 8:
                    displayRecords();
                    break;
                case 9:
                    showMostBorrowed();
                    break;
                case 0:
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }
}
