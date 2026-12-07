import java.util.List;

public class ResultsView extends TablePanel {
    private final String studentNo;

    public ResultsView(String studentNo) {
        super("Code", "Course Unit", "Credits", "Coursework", "Exam", "Total", "Grade");
        this.studentNo = studentNo;
        refresh();
    }

    @Override protected List<Object[]> load() throws Exception {
        return new StudentDao().results(studentNo);
    }
}
