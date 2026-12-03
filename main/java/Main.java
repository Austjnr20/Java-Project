
import timetable.TimetableService;

public class Main {
    public static void main(String[] args) {

        TimetableService service = new TimetableService();

        boolean result = service.addTimetable(
                "BIT 210",
                "CAT",
                "2026-12-15",
                "09:00:00",
                "11:00:00",
                "Semester 1",
                "2026/2027"
        );

        if (result) {
            System.out.println("Test timetable saved!");
        } else {
            System.out.println("Timetable was not saved.");
        }
    }
}
