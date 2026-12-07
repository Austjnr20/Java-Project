import java.util.List;

public class StudentSeatView extends TablePanel {
    private final String studentNo;

    public StudentSeatView(String studentNo) {
        super("Code", "Type", "Date", "Start Time", "Room", "Seat");
        this.studentNo = studentNo;
        refresh();
    }

    @Override protected List<Object[]> load() throws Exception {
        return new StudentDao().seats(studentNo);
    }
}
