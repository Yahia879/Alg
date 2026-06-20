package library;

import java.time.LocalDate;
import java.util.*;

public class LibrarySystem {
    private AVLTree bookTree;
    private List<BorrowRecord> borrowRecords;
    private static final int MAX_BORROW_LIMIT = 3; // الحد الأقصى للاستعارات النشطة لكل شخص

    public LibrarySystem() {
        this.bookTree = new AVLTree();
        this.borrowRecords = new ArrayList<>();
    }

    // 1. إضافة كتاب جديد
    public void addBook(String isbn, String title, String author, int totalCopies) {
        Book existing = bookTree.search(isbn);
        if (existing != null) {
            System.out.println("تنبيه: الكتاب ذو الرقم ISBN " + isbn + " موجود بالفعل. سيتم تحديث تفاصيله.");
            existing.setTitle(title);
            existing.setAuthor(author);
            existing.updateCopies(totalCopies);
        } else {
            Book newBook = new Book(isbn, title, author, totalCopies);
            bookTree.insert(newBook);
            System.out.println("تمت إضافة الكتاب بنجاح: " + title);
        }
    }

    // 2. البحث عن كتاب
    public Book searchBook(String isbn) {
        return bookTree.search(isbn);
    }

    // 3. تعديل عدد النسخ
    public void updateBookCopies(String isbn, int newTotalCopies) {
        Book book = bookTree.search(isbn);
        if (book != null) {
            book.updateCopies(newTotalCopies);
            System.out.println("تم تحديث نسخ الكتاب [" + book.getTitle() + "] إلى: " + newTotalCopies);
            
            // تحقق ديناميكي: إذا تم زيادة النسخ وكانت هناك قائمة انتظار، نلبي الطلبات فوراً بالتفويض للكتاب
            while (book.isAvailable() && !book.getWaitingList().isEmpty()) {
                WaitingRequest request = book.popNextWaitingBorrower();
                System.out.println(">> [تحديث ديناميكي] يتوفر الآن نسخة للكتاب. تخصيص تلقائي للطالب المنتظر: " + request.getStudentName());
                processBorrowing(request.getStudentName(), request.isGraduating(), book, LocalDate.now(), LocalDate.now().plusDays(14));
            }
        } else {
            System.out.println("خطأ: الكتاب غير موجود لتحديث النسخ.");
        }
    }

    // 4. حذف كتاب
    public void deleteBook(String isbn) {
        Book book = bookTree.search(isbn);
        if (book != null) {
            bookTree.delete(isbn);
            System.out.println("تم حذف الكتاب [" + book.getTitle() + "] من النظام.");
        } else {
            System.out.println("خطأ: الكتاب ذو الرقم ISBN " + isbn + " غير موجود لحذفه.");
        }
    }

    // 5. استعارة كتاب مع التحقق من القيود وقائمة الانتظار بالتفويض
    public void borrowBook(String borrowerName, boolean isGraduating, String isbn, LocalDate borrowDate, LocalDate expectedReturnDate) {
        Book book = bookTree.search(isbn);
        if (book == null) {
            System.out.println("خطأ: الكتاب ذو الرقم ISBN " + isbn + " غير موجود في النظام.");
            return;
        }

        // قيد 1: التحقق من الحد الأقصى للاستعارات النشطة للمستعير
        int activeBorrows = countActiveBorrows(borrowerName);
        if (activeBorrows >= MAX_BORROW_LIMIT) {
            System.out.println("رفض الاستعارة: المستعير [" + borrowerName + "] تجاوز الحد الأقصى للاستعارات المسموحة (" + MAX_BORROW_LIMIT + ").");
            return;
        }

        // قيد 2: التحقق من عدم استعارة نفس الكتاب مرتين نشطتين لنفس الشخص
        if (hasActiveBorrowForBook(borrowerName, isbn)) {
            System.out.println("رفض الاستعارة: المستعير [" + borrowerName + "] يستعير نسخة نشطة من هذا الكتاب بالفعل حالياً.");
            return;
        }

        // تفويض عملية الاستعارة للكتاب نفسه
        if (book.borrowBook()) {
            BorrowRecord record = new BorrowRecord(borrowerName, isGraduating, book.getIsbn(), borrowDate, expectedReturnDate);
            borrowRecords.add(record);
            System.out.println("تمت عملية الاستعارة بنجاح! السجل: " + record);
        } else {
            // تفويض إضافة المستعير إلى قائمة الانتظار (Priority Queue) داخل الكتاب
            book.addToWaitingList(borrowerName, isGraduating);
            System.out.println("الكتاب [" + book.getTitle() + "] غير متوفر حالياً. تم إدراج [" + borrowerName + "] في قائمة الانتظار بالأولوية المناسبة.");
            System.out.println("ترتيب الانتظار الحالي للكتاب: " + book.getWaitingList().size() + " طلبات.");
        }
    }

    private void processBorrowing(String borrowerName, boolean isGraduating, Book book, LocalDate borrowDate, LocalDate expectedReturnDate) {
        // تفويض الاستعارة للكتاب
        if (book.borrowBook()) {
            BorrowRecord record = new BorrowRecord(borrowerName, isGraduating, book.getIsbn(), borrowDate, expectedReturnDate);
            borrowRecords.add(record);
            System.out.println("تمت عملية الاستعارة بنجاح! السجل: " + record);
        }
    }

    // 6. إرجاع كتاب وتوزيع النسخة المرجعة ديناميكياً
    public void returnBook(String borrowerName, String isbn) {
        BorrowRecord activeRecord = findActiveRecord(borrowerName, isbn);
        if (activeRecord == null) {
            System.out.println("خطأ: لم يتم العثور على سجل استعارة نشط للمستعير [" + borrowerName + "] والكتاب ذو الـ ISBN " + isbn);
            return;
        }

        // تحديث السجل كمرتجع
        activeRecord.setReturned(true);
        System.out.println("تم إرجاع الكتاب بنجاح. تحديث سجل الاستعارة رقم: " + activeRecord.getRecordId());

        Book book = bookTree.search(isbn);
        if (book != null) {
            // تفويض إرجاع النسخة للكتاب أولاً
            book.returnBook();
            
            // تحديث ديناميكي: التحقق مما إذا كان هناك طلاب في قائمة الانتظار
            if (!book.getWaitingList().isEmpty()) {
                // تفويض سحب الطالب التالي للكتاب
                WaitingRequest nextRequest = book.popNextWaitingBorrower();
                System.out.println(">> [تحديث ديناميكي] تم سحب الطالب [" + nextRequest.getStudentName() + "] (خريج: " + nextRequest.isGraduating() + ") من قائمة الانتظار وتخصيص الكتاب له مباشرة.");
                
                // عملية استعارة تلقائية للطالب المسحوب (والتي ستطرح النسخة المرجعة مجدداً)
                processBorrowing(nextRequest.getStudentName(), nextRequest.isGraduating(), book, LocalDate.now(), LocalDate.now().plusDays(14));
            } else {
                System.out.println("تم زيادة النسخ المتاحة للكتاب [" + book.getTitle() + "] بمقدار 1. المتاح حالياً: " + book.getAvailableCopies());
            }
        }
    }

    // 7. التقارير التحليلية
    public void printAnalyticalReports() {
        System.out.println("\n================= التقارير التحليلية للـمكتبة =================");
        
        List<Book> allBooks = bookTree.getAllBooks();

        // أ. إجمالي الكتب المتوفرة في المكتبة
        int totalAvailable = 0;
        for (Book b : allBooks) {
            totalAvailable += b.getAvailableCopies();
        }
        System.out.println("1. إجمالي عدد الكتب المتوفرة للاستعارة حالياً: " + totalAvailable);

        // ب. الكتب الأكثر استعارة (مرتبة تنازلياً حسب borrowCount)
        System.out.println("\n2. الكتب الأكثر استعارة:");
        List<Book> sortedByBorrow = new ArrayList<>(allBooks);
        sortedByBorrow.sort((b1, b2) -> Integer.compare(b2.getBorrowCount(), b1.getBorrowCount()));
        
        int limit = Math.min(5, sortedByBorrow.size());
        for (int i = 0; i < limit; i++) {
            Book b = sortedByBorrow.get(i);
            System.out.println("   - [" + b.getTitle() + "] للكاتب (" + b.getAuthor() + ") - استعير: " + b.getBorrowCount() + " مرة/مرات.");
        }

        // ج. المؤلفون الأكثر قراءة
        System.out.println("\n3. المؤلفون الأكثر قراءة (حسب عدد الاستعارات لجميع كتبهم):");
        Map<String, Integer> authorBorrowMap = new HashMap<>();
        for (Book b : allBooks) {
            authorBorrowMap.put(b.getAuthor(), authorBorrowMap.getOrDefault(b.getAuthor(), 0) + b.getBorrowCount());
        }

        List<Map.Entry<String, Integer>> sortedAuthors = new ArrayList<>(authorBorrowMap.entrySet());
        sortedAuthors.sort((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()));

        int authorLimit = Math.min(5, sortedAuthors.size());
        for (int i = 0; i < authorLimit; i++) {
            Map.Entry<String, Integer> entry = sortedAuthors.get(i);
            System.out.println("   - الكاتب: [" + entry.getKey() + "] - إجمالي استعارات كتبه: " + entry.getValue() + " مرة/مرات.");
        }
        System.out.println("=============================================================");
    }

    // عرض جميع الكتب
    public void printAllBooks() {
        System.out.println("\n--- قائمة الكتب المتوفرة في شجرة AVL (مرتبة حسب ISBN) ---");
        List<Book> books = bookTree.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("المكتبة فارغة حالياً.");
        } else {
            for (Book b : books) {
                System.out.println(b);
            }
        }
        System.out.println("---------------------------------------------------------");
    }

    // عرض كل سجلات الاستعارة
    public void printAllRecords() {
        System.out.println("\n--- سجلات الاستعارة الكلية في النظام ---");
        if (borrowRecords.isEmpty()) {
            System.out.println("لا توجد سجلات استعارة حالياً.");
        } else {
            for (BorrowRecord r : borrowRecords) {
                System.out.println(r);
            }
        }
        System.out.println("----------------------------------------");
    }

    private int countActiveBorrows(String borrowerName) {
        int count = 0;
        for (BorrowRecord r : borrowRecords) {
            if (r.getBorrowerName().equalsIgnoreCase(borrowerName) && !r.isReturned()) {
                count++;
            }
        }
        return count;
    }

    private boolean hasActiveBorrowForBook(String borrowerName, String isbn) {
        for (BorrowRecord r : borrowRecords) {
            if (r.getBorrowerName().equalsIgnoreCase(borrowerName) && r.getBookIsbn().equals(isbn) && !r.isReturned()) {
                return true;
            }
        }
        return false;
    }

    private BorrowRecord findActiveRecord(String borrowerName, String isbn) {
        for (BorrowRecord r : borrowRecords) {
            if (r.getBorrowerName().equalsIgnoreCase(borrowerName) && r.getBookIsbn().equals(isbn) && !r.isReturned()) {
                return r;
            }
        }
        return null;
    }
}
