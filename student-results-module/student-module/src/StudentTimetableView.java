import java.util.List;

public class StudentTimetableView extends TablePanel {
    private final String studentNo;

    public StudentTimetableView(String studentNo) {
        super("Code", "Course Unit", "Type", "Date", "Start Time");
        this.studentNo = studentNo;
        refresh();
    }

    @Override protected List<Object[]> load() throws Exception {
        return new StudentDao().timetable(studentNo);
    }
}
