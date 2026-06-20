package library;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        LibrarySystem manager = new LibrarySystem();

        System.out.println("==================================================================");
        System.out.println("       بدء اختبار نظام إدارة المكتبة الرقمية (خوارزميات 2)        ");
        System.out.println("==================================================================");

        // 1 & 2. اختبار إضافة كتب جديدة (بترتيب متسلسل لإظهار فاعلية توازن شجرة AVL)
        System.out.println("\n--- [1] إضافة كتب بترتيب متتالٍ (سيتكفل الـ AVL بموازنة نفسه تلقائياً) ---");
        manager.addBook("1001", "Introduction to Algorithms", "Thomas H. Cormen", 2);
        manager.addBook("1002", "Clean Code", "Robert C. Martin", 1);
        manager.addBook("1003", "Design Patterns", "Erich Gamma", 0); // كتاب غير متوفر أصلاً
        manager.addBook("1004", "Effective Java", "Joshua Bloch", 1);
        manager.addBook("1005", "Refactoring", "Martin Fowler", 3);

        manager.printAllBooks();

        // 3. اختبار البحث عن كتاب
        System.out.println("\n--- [2] البحث عن كتاب بالـ ISBN ---");
        Book searchResult = manager.searchBook("1002");
        if (searchResult != null) {
            System.out.println("تم العثور على الكتاب: " + searchResult.getTitle() + " للكاتب: " + searchResult.getAuthor());
        } else {
            System.out.println("الكتاب غير موجود!");
        }

        // 4. اختبار تعديل عدد النسخ
        System.out.println("\n--- [3] تعديل عدد نسخ كتاب ---");
        manager.updateBookCopies("1002", 3); // تعديل نسخ Clean Code من 1 إلى 3
        manager.printAllBooks();

        // 5. اختبار استعارة الكتب والتحقق من القيود
        System.out.println("\n--- [4] اختبار استعارة الكتب والقيود (الحد الأقصى 3 كتب نشطة) ---");
        // استعارة كتب متوفرة
        manager.borrowBook("Ahmad", false, "1001", LocalDate.now(), LocalDate.now().plusDays(14));
        manager.borrowBook("Ahmad", false, "1002", LocalDate.now(), LocalDate.now().plusDays(14));
        manager.borrowBook("Ahmad", false, "1004", LocalDate.now(), LocalDate.now().plusDays(14));
        
        // محاولة استعارة كتاب رابع (قيد تجاوز الحد الأقصى للاستعارة)
        System.out.println("\n** محاولة استعارة كتاب رابع لأحمد (يجب أن تفشل بسبب القيد):");
        manager.borrowBook("Ahmad", false, "1005", LocalDate.now(), LocalDate.now().plusDays(14));

        // محاولة استعارة نفس الكتاب مرتين
        System.out.println("\n** محاولة استعارة نفس الكتاب (1001) مرة أخرى لأحمد (يجب أن تفشل):");
        manager.borrowBook("Ahmad", false, "1001", LocalDate.now(), LocalDate.now().plusDays(14));

        manager.printAllRecords();

        // 6. اختبار طابور الأولويات (Priority Queue) عند عدم توفر كتاب
        System.out.println("\n--- [5] اختبار طابور الأولويات (Priority Queue) للكتب غير المتوفرة ---");
        // كتاب Design Patterns (ISBN: 1003) نسخه المتاحة = 0
        System.out.println("حالة كتاب Design Patterns الحالية: " + manager.searchBook("1003"));

        System.out.println("\n** إدراج طلبات استعارة لكتاب غير متوفر:");
        // 1. طالب عادي (Sami - عادي)
        manager.borrowBook("Sami", false, "1003", LocalDate.now(), LocalDate.now().plusDays(14));
        // 2. طالب خريج (Fadi - خريج) -> يجب أن يتصدر الطابور
        manager.borrowBook("Fadi", true, "1003", LocalDate.now(), LocalDate.now().plusDays(14));
        // 3. طالب عادي (Laila - عادية) -> تأتي بعد سامي
        manager.borrowBook("Laila", false, "1003", LocalDate.now(), LocalDate.now().plusDays(14));
        // 4. طالب خريج (Haya - خريجة) -> تأتي بعد فادي وقبل سامي
        manager.borrowBook("Haya", true, "1003", LocalDate.now(), LocalDate.now().plusDays(14));

        // 7. اختبار التحديث الديناميكي عند إرجاع كتاب أو إضافة نسخ
        System.out.println("\n--- [6] التحديث الديناميكي عند إرجاع كتاب (توزيع تلقائي للمنتظرين بالأولوية) ---");
        System.out.println("أولاً: زيادة عدد نسخ كتاب 1003 لتصبح نسخة واحدة (يجب أن تذهب تلقائياً لفادي الخريج):");
        manager.updateBookCopies("1003", 1); 

        System.out.println("\nثانياً: إرجاع الكتاب 1003 من فادي (يجب أن يذهب تلقائياً لهيا الخريجة):");
        manager.returnBook("Fadi", "1003");

        System.out.println("\nثالثاً: إرجاع الكتاب 1003 من هيا (يجب أن يذهب تلقائياً لسامي الطالب العادي - لأنه طلب قبل ليلى):");
        manager.returnBook("Haya", "1003");

        System.out.println("\nرابعاً: إرجاع الكتاب 1003 من سامي (يجب أن يذهب تلقائياً لليلى الطالبة العادية):");
        manager.returnBook("Sami", "1003");

        System.out.println("\nخامساً: إرجاع الكتاب 1003 من ليلى (لا يوجد منتظرون الآن، يجب أن تزيد النسخ المتاحة في المكتبة):");
        manager.returnBook("Laila", "1003");

        // 8. طباعة التقارير التحليلية
        manager.printAnalyticalReports();

        // 9. اختبار حذف كتاب
        System.out.println("\n--- [7] اختبار حذف كتاب من شجرة AVL ---");
        manager.deleteBook("1005"); // حذف Refactoring
        manager.printAllBooks();

        System.out.println("\n==================================================================");
        System.out.println("                   انتهى اختبار النظام بنجاح                      ");
        System.out.println("==================================================================");
    }
}
