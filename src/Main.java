public class Main {
    public static void main(String[] args) {
        Spreadsheet sheet = new Spreadsheet();

        // Basic test
        sheet.setCellValue("A1", 13);
        sheet.setCellValue("A2", 14);
        System.out.println("A1 = " + sheet.getCellValue("A1")); // 13
        System.out.println("A2 = " + sheet.getCellValue("A2")); // 14

        sheet.setCellValue("A3", "=A1+A2");
        System.out.println("A3 = " + sheet.getCellValue("A3")); // 27

        sheet.setCellValue("A4", "=A1+A2+A3");
        System.out.println("A4 = " + sheet.getCellValue("A4")); // 54

        // Update and recheck
        sheet.setCellValue("A1", 20);
        System.out.println("After changing A1=20, A3 = " + sheet.getCellValue("A3")); // 34
        System.out.println("After changing A1=20, A4 = " + sheet.getCellValue("A4")); // 68

        // Unset reference test
        System.out.println("\nTesting unset reference:");
        try {
            sheet.setCellValue("B1", "=B2+5"); // B2 not set
            System.out.println("B1 = " + sheet.getCellValue("B1"));
        } catch (Exception e) {
            System.out.println("Error (expected): " + e.getMessage());
        }

        // Circular reference test
        System.out.println("\nTesting circular reference:");
        try {
            sheet.setCellValue("C1", "=C2+1");
            sheet.setCellValue("C2", "=C1+1");
            System.out.println("C1 = " + sheet.getCellValue("C1"));
        } catch (Exception e) {
            System.out.println("Error (expected circular): " + e.getMessage());
        }
    }
}
