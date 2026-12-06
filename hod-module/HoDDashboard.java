import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashSet;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.prefs.Preferences;

public class HoDDashboard extends JFrame {
    private final String username;
    private final String  DeptId;
    private JPanel contentPanel;
    private JLabel WelcomeLabel;
    private CardLayout cardLayout;


    private JPanel currentVisiblePanel;
    private JPanel dashboardPanel;
    private JPanel timetablePanel;
    private JPanel venuePanel;
    private JPanel coursePanel;
    private JPanel staffPanel;
    private JPanel studentPanel;
    private JLabel deptLabel;
    private JLabel courseCountLabel;
    private JLabel staffCountLabel;
    private JLabel studentCountLabel;
    private JLabel examCountLabel;
    private JComboBox<String> yearFilter;
    private JComboBox<String> semFilter;
    private JComboBox<String> courseFilter;
    private JComboBox<String> seatYearFilter;
    private JComboBox<String> seatSemFilter;
    private JComboBox<String> seatCourseFilter;
    private JComboBox<String> courseYearBox;
    private JComboBox<String> courseSemBox;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> studentSorter;
    private DefaultTableModel upcomingModel;
    private DefaultTableModel timetableModel;
    private DefaultTableModel venueModel;
    private DefaultTableModel seatModel;
    private DefaultTableModel courseModel;
    private DefaultTableModel staffModel;
    private DefaultTableModel studentModel;
    private JPanel messagePanel;
    private JPanel salaryPanel;
    private JLabel complaintCountLabel;
    private JLabel basicLabel;
    private JLabel allowanceLabel;
    private JLabel deductionLabel;
    private JLabel netLabel;
    private JComboBox<String> complaintStatusBox;
    private JComboBox<String> composeBox;
    private JTextField subjectField;
    private JTextArea complaintText;
    private JTextArea replyArea;
    private JTextArea msgBody;
    private JTextArea composeBody;
    private JTable complaintTable;
    private JTable msgTable;
    private JTable salaryTable;
    private DefaultTableModel complaintModel;
    private DefaultTableModel msgModel;
    private DefaultTableModel salaryModel;
    private ArrayList<String> composeIds=new ArrayList<>();
    private String hodStaffId=null;
    private DefaultTableModel dashMsgModel;
    private JLabel dashNetLabel;
    private JLabel dashPayLabel;
    private JPanel marksPanel;
    private JComboBox<String> marksCourseBox;
    private JLabel marksSummary;
    private JTable marksTable;
    private DefaultTableModel marksModel;
    private HashSet<Integer> changedRows=new HashSet<>();
    private boolean loadingMarks=false;
    private BellButton bellButton;
    private JLabel dbStatusLabel;
    private JTabbedPane messageTabs;
    private String lastDbError=null;
    private ArrayList<String[]> notifications=new ArrayList<>();
    private JButton themeButton;
    private boolean darkMode;
    private boolean themeCaptured=false;
    private final Preferences prefs=Preferences.userNodeForPackage(HoDDashboard.class);

    public HoDDashboard(String username, String DeptId){
        this.username=username;
        this.DeptId=DeptId;
        setTitle("HoD Dashboard- " +username);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800,600));
        initUI();
        darkMode=prefs.getBoolean("darkMode",false);
        applyTheme();
        updateThemeButton();
        showPanel("Dashboard");
    }
    private void initUI(){
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(248,245,237));
        //Navigation panel
        JPanel navPanel=new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(new Color(59,72,136));
        navPanel.setPreferredSize(new Dimension(220, getHeight()));
        navPanel.setBorder(new EmptyBorder(20,0,20,0));//padding inside the navpanel

        //our header for the hod dashboard
        JLabel navHeader=new JLabel("HoD Dashboard",SwingConstants.CENTER);
        navHeader.setForeground(new Color(204,214,241));//text color
        navHeader.setFont(new Font("Times New Roman", Font.BOLD,22));
        navHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        navHeader.setBorder(new EmptyBorder(15,10,30,10));
        navPanel.add(navHeader);

        String[]options={"Dashoard","Select Department Timetable", "Exam Venues and Seating","Course Units","Department Staff","Department Students","Enter Marks","Messages","My Salary","Dark Mode","Logout"};
        for (String option:options){
            JButton button=new JButton(option);
            button.setMaximumSize(new Dimension(180,45));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setFocusPainted(false);
            button.setFont(new Font("Times New Roman", Font.BOLD,15));
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(59,72,136));
            button.setText("<html><center>"+option+"</center></html>");
            if (option.equals("Dark Mode")){
                themeButton=button;
            }
            button.addActionListener(e -> handleNavigation(option));
            navPanel.add(button);
            navPanel.add(Box.createRigidArea(new Dimension(0,5)));

        }

        cardLayout=new CardLayout();
        contentPanel=new JPanel(cardLayout);
        contentPanel.setBackground(new Color(248,245,237));

        dashboardPanel=buildDashboardPanel();
        timetablePanel=buildTimetablePanel();
        venuePanel=buildVenuePanel();
        coursePanel=buildCoursePanel();
        staffPanel=buildStaffPanel();
        studentPanel=buildStudentPanel();
        marksPanel=buildMarksPanel();
        messagePanel=buildMessagePanel();
        salaryPanel=buildSalaryPanel();

        contentPanel.add(dashboardPanel,"Dashboard");
        contentPanel.add(timetablePanel,"Timetable");
        contentPanel.add(venuePanel,"Venues");
        contentPanel.add(coursePanel,"Courses");
        contentPanel.add(staffPanel,"Staff");
        contentPanel.add(studentPanel,"Students");
        contentPanel.add(marksPanel,"Marks");
        contentPanel.add(messagePanel,"Messages");
        contentPanel.add(salaryPanel,"Salary");

        add(navPanel, BorderLayout.WEST);
        bellButton=new BellButton();
        bellButton.addActionListener(e -> showNotifications());
        JPanel topBar=new JPanel(new FlowLayout(FlowLayout.RIGHT,20,8));
        topBar.setBackground(new Color(248,245,237));
        dbStatusLabel=new JLabel(" ");
        dbStatusLabel.setFont(new Font("Times New Roman", Font.BOLD,14));
        topBar.add(dbStatusLabel);
        topBar.add(bellButton);

        JPanel centerPanel=new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(248,245,237));
        centerPanel.add(topBar, BorderLayout.NORTH);
        centerPanel.add(contentPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

    }

    private void handleNavigation(String option){
        switch (option){
            case "Dashoard":
                showPanel("Dashboard");
                break;
            case "Select Department Timetable":
                showPanel("Timetable");
                break;
            case "Exam Venues and Seating":
                showPanel("Venues");
                break;
            case "Course Units":
                showPanel("Courses");
                break;
            case "Department Staff":
                showPanel("Staff");
                break;
            case "Department Students":
                showPanel("Students");
                break;
            case "Enter Marks":
                showPanel("Marks");
                break;
            case "Messages":
                showPanel("Messages");
                break;
            case "My Salary":
                showPanel("Salary");
                break;
            case "Dark Mode":
                toggleTheme();
                break;
            case "Logout":
                logout();
                break;
            default:
                break;
        }
    }

    private void showPanel(String name){
        switch (name){
            case "Dashboard":
                loadDashboard();
                currentVisiblePanel=dashboardPanel;
                break;
            case "Timetable":
                loadCourseFilter(courseFilter,yearDigit(yearFilter),semDigit(semFilter));
                loadTimetable();
                currentVisiblePanel=timetablePanel;
                break;
            case "Venues":
                loadCourseFilter(seatCourseFilter,yearDigit(seatYearFilter),semDigit(seatSemFilter));
                loadVenues();
                loadSeats();
                currentVisiblePanel=venuePanel;
                break;
            case "Courses":
                loadCourses();
                currentVisiblePanel=coursePanel;
                break;
            case "Staff":
                loadStaff();
                currentVisiblePanel=staffPanel;
                break;
            case "Students":
                loadStudents();
                currentVisiblePanel=studentPanel;
                break;
            case "Marks":
                loadMarksCourses();
                loadMarks();
                currentVisiblePanel=marksPanel;
                break;
            case "Messages":
                loadComplaints();
                loadInbox();
                loadComposeTo();
                currentVisiblePanel=messagePanel;
                break;
            case "Salary":
                loadSalary();
                currentVisiblePanel=salaryPanel;
                break;
            default:
                break;
        }
        refreshBell();
        cardLayout.show(contentPanel, name);
    }

    private void logout(){
        int choice=JOptionPane.showConfirmDialog(this,"Are you sure you want to logout?","Logout",JOptionPane.YES_NO_OPTION);
        if (choice==JOptionPane.YES_OPTION){
            dispose();
        }
    }

    private JPanel buildDashboardPanel(){
        JPanel panel=new JPanel(new BorderLayout());
        panel.setBackground(new Color(248,245,237));
        panel.setBorder(new EmptyBorder(30,30,30,30));

        WelcomeLabel=new JLabel("Welcome, Dr. "+username);
        WelcomeLabel.setFont(new Font("Times New Roman", Font.BOLD,30));
        WelcomeLabel.setForeground(new Color(59,72,136));

        deptLabel=new JLabel("Head of Department, Computing Department");
        deptLabel.setFont(new Font("Times New Roman", Font.PLAIN,18));
        deptLabel.setForeground(new Color(59,72,136));

        JPanel header=new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(248,245,237));
        header.setBorder(new EmptyBorder(0,0,25,0));
        header.add(WelcomeLabel);
        header.add(deptLabel);
        panel.add(header, BorderLayout.NORTH);

        JPanel stats=new JPanel(new GridLayout(1,5,20,0));
        stats.setBackground(new Color(248,245,237));

        courseCountLabel=new JLabel("0",SwingConstants.CENTER);
        staffCountLabel=new JLabel("0",SwingConstants.CENTER);
        studentCountLabel=new JLabel("0",SwingConstants.CENTER);
        examCountLabel=new JLabel("0",SwingConstants.CENTER);
        complaintCountLabel=new JLabel("0",SwingConstants.CENTER);

        stats.add(buildStatCard("Course Units",courseCountLabel));
        stats.add(buildStatCard("Lecturers",staffCountLabel));
        stats.add(buildStatCard("Students",studentCountLabel));
        stats.add(buildStatCard("Scheduled Papers",examCountLabel));
        stats.add(buildStatCard("Pending Complaints",complaintCountLabel));

        upcomingModel=readOnlyModel(new String[]{"Year","Semester","Code","Course Unit","Date","Start Time"});
        JScrollPane upcomingScroll=new JScrollPane(styledTable(upcomingModel));
        upcomingScroll.setBorder(BorderFactory.createTitledBorder("Upcoming Papers"));

        dashMsgModel=readOnlyModel(new String[]{"Type","From","Subject","Date","Status"});
        JScrollPane msgScroll=new JScrollPane(styledTable(dashMsgModel));
        JButton openMsgBtn=styledButton("Open Messages");
        openMsgBtn.addActionListener(e -> showPanel("Messages"));
        JPanel msgButtonRow=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,5));
        msgButtonRow.setBackground(new Color(248,245,237));
        msgButtonRow.add(openMsgBtn);
        JPanel msgBox=new JPanel(new BorderLayout());
        msgBox.setBackground(new Color(248,245,237));
        msgBox.setBorder(BorderFactory.createTitledBorder("Latest Complaints and Messages"));
        msgBox.add(msgScroll, BorderLayout.CENTER);
        msgBox.add(msgButtonRow, BorderLayout.SOUTH);

        JPanel middle=new JPanel(new GridLayout(1,2,20,0));
        middle.setBackground(new Color(248,245,237));
        middle.add(upcomingScroll);
        middle.add(msgBox);

        JLabel netCaption=new JLabel("Net Pay:");
        netCaption.setFont(new Font("Times New Roman", Font.PLAIN,18));
        dashNetLabel=new JLabel("KES 0");
        dashNetLabel.setFont(new Font("Times New Roman", Font.BOLD,28));
        dashNetLabel.setForeground(new Color(59,72,136));
        dashPayLabel=new JLabel("");
        dashPayLabel.setFont(new Font("Times New Roman", Font.PLAIN,18));
        JButton salaryBtn=styledButton("View Salary");
        salaryBtn.addActionListener(e -> showPanel("Salary"));

        JPanel salaryBox=new JPanel(new FlowLayout(FlowLayout.LEFT,30,10));
        salaryBox.setBackground(new Color(248,245,237));
        salaryBox.setBorder(BorderFactory.createTitledBorder("My Salary"));
        salaryBox.add(netCaption);
        salaryBox.add(dashNetLabel);
        salaryBox.add(dashPayLabel);
        salaryBox.add(salaryBtn);

        JPanel wrapper=new JPanel(new BorderLayout(0,25));
        wrapper.setBackground(new Color(248,245,237));
        wrapper.add(stats, BorderLayout.NORTH);
        wrapper.add(middle, BorderLayout.CENTER);
        wrapper.add(salaryBox, BorderLayout.SOUTH);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatCard(String title, JLabel valueLabel){
        JPanel card=new JPanel(new BorderLayout());
        card.setBackground(new Color(59,72,136));
        card.setBorder(new EmptyBorder(25,10,25,10));

        valueLabel.setFont(new Font("Times New Roman", Font.BOLD,44));
        valueLabel.setForeground(Color.WHITE);

        JLabel titleLabel=new JLabel(title,SwingConstants.CENTER);
        titleLabel.setFont(new Font("Times New Roman", Font.PLAIN,16));
        titleLabel.setForeground(new Color(204,214,241));

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        return card;
    }

    private void loadDashboard(){
        deptLabel.setText("Head of Department, "+deptName());
        courseCountLabel.setText(String.valueOf(count("SELECT COUNT(*) FROM course_unit WHERE home_dept = ?",48)));
        staffCountLabel.setText(String.valueOf(count("SELECT COUNT(*) FROM staff WHERE deptId = ?",12)));
        studentCountLabel.setText(String.valueOf(count("SELECT COUNT(DISTINCT r.studentNo) FROM results r JOIN course_unit c ON r.code = c.code WHERE c.home_dept = ?",135)));
        examCountLabel.setText(String.valueOf(count("SELECT COUNT(*) FROM exam_timetable e JOIN course_unit c ON e.course_code = c.code WHERE c.home_dept = ?",48)));
        complaintCountLabel.setText(String.valueOf(count("SELECT COUNT(*) FROM complaint WHERE staffId = ? AND status = 'Pending'",5,hodId())));
        loadDashboardInbox();
        loadDashboardSalary();
        fill(upcomingModel,"SELECT CONCAT('Year ',SUBSTRING(c.code,6,1)), CONCAT('Sem ',c.semester), c.code, c.name, e.exam_date, e.start_time FROM exam_timetable e JOIN course_unit c ON e.course_code = c.code WHERE c.home_dept = ? AND e.exam_date >= CURDATE() ORDER BY e.exam_date, e.start_time LIMIT 5",6,
                new Object[][]{
                        {"Year 1","Sem 1","COMP 101","Introduction to Computer Science","2026-12-07","09:00"},
                        {"Year 1","Sem 1","COMP 102","Programming Fundamentals","2026-12-07","14:00"},
                        {"Year 1","Sem 1","COMP 103","Computer Organization","2026-12-08","09:00"}},
                DeptId);
    }

    private void loadDashboardInbox(){
        String sql="SELECT 'Complaint', s.name, SUBSTRING(c.message,1,60), DATE_FORMAT(c.submitted_at,'%Y-%m-%d'), c.status "
                +"FROM complaint c JOIN student s ON c.studentNo = s.studentNo WHERE c.staffId = ? "
                +"UNION ALL "
                +"SELECT 'Message', st.name, m.subject, DATE_FORMAT(m.sent_at,'%Y-%m-%d'), IF(m.is_read = 1,'Read','Unread') "
                +"FROM message m JOIN staff st ON m.senderId = st.staffId WHERE m.receiverId = ? "
                +"ORDER BY 4 DESC LIMIT 6";
        fill(dashMsgModel,sql,5,new Object[][]{
                        {"Complaint","Student Five","My coursework mark looks lower than announced","2026-12-04","Pending"},
                        {"Message","Dr. Samuel Kiprono Chebet","Invigilation availability","2026-12-04","Unread"},
                        {"Message","Dr. Esther Akinyi Odhiambo","Venue change request","2026-12-02","Read"}},
                hodId(),hodId());
    }

    private void loadDashboardSalary(){
        DefaultTableModel latest=new DefaultTableModel(0,3);
        fill(latest,"SELECT CONCAT('KES ',FORMAT(net_pay,0)), DATE_FORMAT(pay_month,'%M %Y'), IF(paid_on IS NULL,'Pending',CONCAT('Paid ',DATE_FORMAT(paid_on,'%d %b %Y'))) "
                        +"FROM payslip WHERE staffId = ? ORDER BY pay_month DESC LIMIT 1",3,
                new Object[][]{{"KES 233,580","December 2026","Pending"}},
                hodId());
        if (latest.getRowCount()>0){
            dashNetLabel.setText(String.valueOf(latest.getValueAt(0,0)));
            dashPayLabel.setText(latest.getValueAt(0,1)+": "+latest.getValueAt(0,2));
        }
    }

    private String deptName(){
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement("SELECT name FROM department WHERE DeptId = ?")){
            ps.setString(1,DeptId);
            try (ResultSet rs=ps.executeQuery()){
                if (rs.next()){
                    return rs.getString(1);
                }
            }
        } catch (SQLException ex){
            dbFailed(ex);
            return "Computing Department";
        }
        return "Computing Department";
    }

    private int count(String sql, int demo){
        return count(sql,demo,DeptId);
    }

    private int count(String sql, int demo, String param){
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement(sql)){
            ps.setString(1,param);
            try (ResultSet rs=ps.executeQuery()){
                if (rs.next()){
                    return rs.getInt(1);
                }
            }
        } catch (SQLException ex){
            dbFailed(ex);
            return demo;
        }
        return 0;
    }

    private void fill(DefaultTableModel model, String sql, int cols, Object[][] demo, String... params){
        model.setRowCount(0);
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement(sql)){
            for (int i=0;i<params.length;i++){
                ps.setString(i+1,params[i]);
            }
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()){
                    Object[] row=new Object[cols];
                    for (int i=0;i<cols;i++){
                        row[i]=rs.getString(i+1);
                    }
                    model.addRow(row);
                }
            }
        } catch (SQLException ex){
            dbFailed(ex);
            for (Object[] row:demo){
                model.addRow(row);
            }
        }
    }

    private JComboBox<String> newYearBox(){
        JComboBox<String> box=new JComboBox<>(new String[]{"All Years","Year 1","Year 2","Year 3","Year 4"});
        box.setPreferredSize(new Dimension(110,30));
        return box;
    }

    private JComboBox<String> newSemBox(){
        JComboBox<String> box=new JComboBox<>(new String[]{"Both Semesters","Semester 1","Semester 2"});
        box.setPreferredSize(new Dimension(140,30));
        return box;
    }

    private String yearDigit(JComboBox<String> box){
        int i=box.getSelectedIndex();
        if (i<=0){
            return null;
        }
        return String.valueOf(i);
    }

    private String semDigit(JComboBox<String> box){
        int i=box.getSelectedIndex();
        if (i<=0){
            return null;
        }
        return String.valueOf(i);
    }

    private String filterSql(String year, String sem, String code, ArrayList<String> params){
        String sql="";
        if (year!=null){
            sql+="AND SUBSTRING(c.code,6,1) = ? ";
            params.add(year);
        }
        if (sem!=null){
            sql+="AND c.semester = ? ";
            params.add(sem);
        }
        if (code!=null){
            sql+="AND c.code = ? ";
            params.add(code);
        }
        return sql;
    }

    private JPanel buildTimetablePanel(){
        yearFilter=newYearBox();
        semFilter=newSemBox();
        courseFilter=new JComboBox<>();
        courseFilter.setPreferredSize(new Dimension(300,30));
        ActionListener refilter=e -> {
            loadCourseFilter(courseFilter,yearDigit(yearFilter),semDigit(semFilter));
            loadTimetable();
        };
        yearFilter.addActionListener(refilter);
        semFilter.addActionListener(refilter);

        JButton loadBtn=styledButton("Load Timetable");
        loadBtn.addActionListener(e -> loadTimetable());

        JButton exportBtn=styledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportTable(timetableModel,"department_timetable.csv"));

        timetableModel=readOnlyModel(new String[]{"Year","Semester","Code","Course Unit","Date","Start Time","End Time"});

        return buildTablePanel("Department Timetable",styledTable(timetableModel),new JLabel("Year:"),yearFilter,new JLabel("Semester:"),semFilter,new JLabel("Course Unit:"),courseFilter,loadBtn,exportBtn);
    }

    private void loadCourseFilter(JComboBox<String> box, String year, String sem){
        box.removeAllItems();
        box.addItem("All Course Units");
        ArrayList<String> params=new ArrayList<>();
        params.add(DeptId);
        String sql="SELECT c.code, c.name FROM course_unit c WHERE c.home_dept = ? "+filterSql(year,sem,null,params)+"ORDER BY SUBSTRING(c.code,6,1), c.semester, c.code";
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement(sql)){
            for (int i=0;i<params.size();i++){
                ps.setString(i+1,params.get(i));
            }
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()){
                    box.addItem(rs.getString("code")+" : "+rs.getString("name"));
                }
            }
        } catch (SQLException ex){
            dbFailed(ex);
            box.addItem("COMP 305 : Object Oriented Programming II");
            box.addItem("COMP 330 : API Design and Implementation");
            box.addItem("COMP 310 : Database Systems");
        }
    }

    private String selectedCode(JComboBox<String> box){
        Object item=box.getSelectedItem();
        if (item==null || Objects.equals(item.toString(),"All Course Units")){
            return null;
        }
        return item.toString().split(" : ")[0].trim();
    }

    private void loadTimetable(){
        ArrayList<String> params=new ArrayList<>();
        params.add(DeptId);
        String sql="SELECT CONCAT('Year ',SUBSTRING(c.code,6,1)), CONCAT('Sem ',c.semester), c.code, c.name, e.exam_date, e.start_time, e.end_time "
                +"FROM exam_timetable e JOIN course_unit c ON e.course_code = c.code "
                +"WHERE c.home_dept = ? "
                +filterSql(yearDigit(yearFilter),semDigit(semFilter),selectedCode(courseFilter),params)
                +"ORDER BY e.exam_date, e.start_time";
        Object[][] demo={
                {"Year 3","Sem 1","COMP 305","Object Oriented Programming II","2026-12-16","09:00","12:00"},
                {"Year 3","Sem 1","COMP 330","API Design and Implementation","2026-12-17","14:00","17:00"},
                {"Year 3","Sem 2","COMP 310","Database Systems","2027-04-20","09:00","12:00"}};
        fill(timetableModel,sql,7,demo,params.toArray(new String[0]));
    }

    private JPanel buildVenuePanel(){
        JPanel panel=new JPanel(new BorderLayout(10,10));
        panel.setBackground(new Color(248,245,237));
        panel.setBorder(new EmptyBorder(25,25,25,25));

        JLabel title=new JLabel("Exam Venues and Seating");
        title.setFont(new Font("Times New Roman", Font.BOLD,26));
        title.setForeground(new Color(59,72,136));

        JButton exportVenueBtn=styledButton("Export Venues");
        exportVenueBtn.addActionListener(e -> exportTable(venueModel,"department_venues.csv"));

        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        top.setBackground(new Color(248,245,237));
        top.add(title);
        top.add(Box.createRigidArea(new Dimension(30,0)));
        top.add(exportVenueBtn);
        panel.add(top, BorderLayout.NORTH);

        venueModel=readOnlyModel(new String[]{"Year","Semester","Code","Course Unit","Venue","Capacity","Date","Start Time"});
        JScrollPane venueScroll=new JScrollPane(styledTable(venueModel));
        venueScroll.setBorder(BorderFactory.createTitledBorder("Exam Venues"));

        seatYearFilter=newYearBox();
        seatSemFilter=newSemBox();
        seatCourseFilter=new JComboBox<>();
        seatCourseFilter.setPreferredSize(new Dimension(260,30));
        ActionListener refilter=e -> {
            loadCourseFilter(seatCourseFilter,yearDigit(seatYearFilter),semDigit(seatSemFilter));
            loadSeats();
        };
        seatYearFilter.addActionListener(refilter);
        seatSemFilter.addActionListener(refilter);
        JButton seatBtn=styledButton("Load Seating");
        seatBtn.addActionListener(e -> loadSeats());
        JButton exportSeatBtn=styledButton("Export Seating");
        exportSeatBtn.addActionListener(e -> exportTable(seatModel,"department_seating.csv"));

        JPanel seatTop=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        seatTop.setBackground(new Color(248,245,237));
        seatTop.add(new JLabel("Year:"));
        seatTop.add(seatYearFilter);
        seatTop.add(new JLabel("Semester:"));
        seatTop.add(seatSemFilter);
        seatTop.add(new JLabel("Course Unit:"));
        seatTop.add(seatCourseFilter);
        seatTop.add(seatBtn);
        seatTop.add(exportSeatBtn);

        seatModel=readOnlyModel(new String[]{"Registration No","Student Name","Course Code","Venue","Seat Number"});
        JPanel seatPanel=new JPanel(new BorderLayout());
        seatPanel.setBackground(new Color(248,245,237));
        seatPanel.setBorder(BorderFactory.createTitledBorder("Seating Plan"));
        seatPanel.add(seatTop, BorderLayout.NORTH);
        seatPanel.add(new JScrollPane(styledTable(seatModel)), BorderLayout.CENTER);

        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT, venueScroll, seatPanel);
        split.setResizeWeight(0.4);
        split.setBorder(null);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void loadVenues(){
        String sql="SELECT CONCAT('Year ',SUBSTRING(c.code,6,1)), CONCAT('Sem ',c.semester), c.code, c.name, r.roomName, r.capacity, ra.date, ra.startTime "
                +"FROM room_allocation ra "
                +"JOIN room r ON ra.roomId = r.roomId "
                +"JOIN course_unit c ON ra.course_unit = c.code "
                +"WHERE c.home_dept = ? ORDER BY ra.date, ra.startTime";
        fill(venueModel,sql,8,new Object[][]{
                        {"Year 3","Sem 1","COMP 305","Object Oriented Programming II","Computer Lab 3","40","2026-12-16","09:00"},
                        {"Year 3","Sem 1","COMP 330","API Design and Implementation","Lecture Theatre 2","100","2026-12-17","14:00"},
                        {"Year 3","Sem 2","COMP 310","Database Systems","Computer Lab 1","60","2027-04-20","09:00"}},
                DeptId);
    }

    private void loadSeats(){
        ArrayList<String> params=new ArrayList<>();
        params.add(DeptId);
        String sql="SELECT s.registrationNo, s.name, sa.course_code, r.roomName, sa.seat_number "
                +"FROM seat_allocation sa "
                +"JOIN student s ON sa.studentNo = s.studentNo "
                +"JOIN room r ON sa.roomId = r.roomId "
                +"JOIN course_unit c ON sa.course_code = c.code "
                +"WHERE c.home_dept = ? "
                +filterSql(yearDigit(seatYearFilter),semDigit(seatSemFilter),selectedCode(seatCourseFilter),params)
                +"ORDER BY sa.course_code, sa.seat_number";
        Object[][] demo={
                {"IN13/00001/24","Student One","COMP 305","Computer Lab 3","A1"},
                {"IN13/00002/24","Student Two","COMP 305","Computer Lab 3","A2"},
                {"IN13/00003/24","Student Three","COMP 330","Lecture Theatre 2","B7"}};
        fill(seatModel,sql,5,demo,params.toArray(new String[0]));
    }

    private JPanel buildCoursePanel(){
        courseYearBox=newYearBox();
        courseSemBox=newSemBox();
        ActionListener reload=e -> loadCourses();
        courseYearBox.addActionListener(reload);
        courseSemBox.addActionListener(reload);
        JButton exportBtn=styledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportTable(courseModel,"department_course_units.csv"));
        courseModel=readOnlyModel(new String[]{"Year","Semester","Code","Course Unit","Credit Units","Lecturer","Students"});
        return buildTablePanel("Course Units",styledTable(courseModel),new JLabel("Year:"),courseYearBox,new JLabel("Semester:"),courseSemBox,exportBtn);
    }

    private void loadCourses(){
        ArrayList<String> params=new ArrayList<>();
        params.add(DeptId);
        String sql="SELECT CONCAT('Year ',SUBSTRING(c.code,6,1)), CONCAT('Sem ',c.semester), c.code, c.name, c.credit_units, st.name, "
                +"(SELECT COUNT(*) FROM results r WHERE r.code = c.code) "
                +"FROM course_unit c "
                +"LEFT JOIN teaching_assignment ta ON ta.course_code = c.code "
                +"LEFT JOIN staff st ON ta.staffId = st.staffId "
                +"WHERE c.home_dept = ? "
                +filterSql(yearDigit(courseYearBox),semDigit(courseSemBox),null,params)
                +"ORDER BY SUBSTRING(c.code,6,1), c.semester, c.code";
        fill(courseModel,sql,7,new Object[][]{
                        {"Year 3","Sem 1","COMP 305","Object Oriented Programming II","4","Dr. Mercy Jepchirchir Koech","32"},
                        {"Year 3","Sem 1","COMP 330","API Design and Implementation","3","Dr. Lilian Achieng Owino","32"},
                        {"Year 3","Sem 2","COMP 310","Database Systems","4","Dr. Esther Akinyi Odhiambo","32"}},
                params.toArray(new String[0]));
    }

    private JPanel buildStaffPanel(){
        JButton exportBtn=styledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportTable(staffModel,"department_staff.csv"));
        staffModel=readOnlyModel(new String[]{"Staff No","Name","Rank","Course Units"});
        return buildTablePanel("Department Staff",styledTable(staffModel),exportBtn);
    }

    private void loadStaff(){
        String sql="SELECT st.staffId, st.name, st.`rank`, "
                +"(SELECT GROUP_CONCAT(ta.course_code ORDER BY ta.course_code SEPARATOR ', ') FROM teaching_assignment ta WHERE ta.staffId = st.staffId) "
                +"FROM staff st WHERE st.deptId = ? ORDER BY st.staffId";
        fill(staffModel,sql,4,new Object[][]{
                        {"ST001","Dr. Grace Wanjiru Kamau","Professor","COMP 101, COMP 113"},
                        {"ST002","Dr. Samuel Kiprono Chebet","Senior Lecturer","COMP 102, COMP 114"},
                        {"ST003","Dr. Esther Akinyi Odhiambo","Senior Lecturer","COMP 103, COMP 115"}},
                DeptId);
    }

    private JPanel buildStudentPanel(){
        studentModel=readOnlyModel(new String[]{"Student No","Registration No","Name","Year","Course Units"});
        JTable table=styledTable(studentModel);
        studentSorter=new TableRowSorter<>(studentModel);
        table.setRowSorter(studentSorter);

        searchField=new JTextField(20);
        searchField.setPreferredSize(new Dimension(220,30));
        searchField.addKeyListener(new KeyAdapter(){
            @Override
            public void keyReleased(KeyEvent e){
                String text=searchField.getText().trim();
                if (text.isEmpty()){
                    studentSorter.setRowFilter(null);
                } else {
                    studentSorter.setRowFilter(RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(text)));
                }
            }
        });

        JButton exportBtn=styledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportTable(studentModel,"department_students.csv"));

        return buildTablePanel("Department Students",table,new JLabel("Search:"),searchField,exportBtn);
    }

    private void loadStudents(){
        String sql="SELECT s.studentNo, s.registrationNo, s.name, CONCAT('Year ',MIN(SUBSTRING(c.code,6,1))), COUNT(*) "
                +"FROM results r "
                +"JOIN student s ON r.studentNo = s.studentNo "
                +"JOIN course_unit c ON r.code = c.code "
                +"WHERE c.home_dept = ? "
                +"GROUP BY s.studentNo, s.registrationNo, s.name "
                +"ORDER BY MIN(SUBSTRING(c.code,6,1)), s.registrationNo";
        fill(studentModel,sql,5,new Object[][]{
                        {"S001","IN13/00001/24","Student One","Year 3","12"},
                        {"S002","IN13/00002/24","Student Two","Year 3","12"},
                        {"S003","IN13/00003/24","Student Three","Year 3","12"}},
                DeptId);
    }

    private JPanel buildTablePanel(String titleText, JTable table, JComponent... controls){
        JPanel panel=new JPanel(new BorderLayout(10,10));
        panel.setBackground(new Color(248,245,237));
        panel.setBorder(new EmptyBorder(25,25,25,25));

        JLabel title=new JLabel(titleText);
        title.setFont(new Font("Times New Roman", Font.BOLD,26));
        title.setForeground(new Color(59,72,136));

        JPanel titleRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        titleRow.setBackground(new Color(248,245,237));
        titleRow.add(title);

        JPanel controlRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        controlRow.setBackground(new Color(248,245,237));
        for (JComponent c:controls){
            controlRow.add(c);
        }

        JPanel top=new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(new Color(248,245,237));
        top.add(titleRow);
        top.add(controlRow);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void exportTable(DefaultTableModel model, String fileName){
        JFileChooser chooser=new JFileChooser();
        chooser.setSelectedFile(new File(fileName));
        if (chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION){
            return;
        }
        try (PrintWriter out=new PrintWriter(new FileWriter(chooser.getSelectedFile()))){
            for (int c=0;c<model.getColumnCount();c++){
                out.print((c>0 ? "," : "")+model.getColumnName(c));
            }
            out.println();
            for (int r=0;r<model.getRowCount();r++){
                for (int c=0;c<model.getColumnCount();c++){
                    Object v=model.getValueAt(r,c);
                    String text=v==null ? "" : v.toString().replace("\"","\"\"");
                    out.print((c>0 ? "," : "")+"\""+text+"\"");
                }
                out.println();
            }
            JOptionPane.showMessageDialog(this,"Exported successfully");
        } catch (IOException ex){
            JOptionPane.showMessageDialog(this,"Could not export: "+ex.getMessage());
        }
    }

    private class BellButton extends JButton{
        private int count=0;

        BellButton(){
            setPreferredSize(new Dimension(46,46));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setForeground(new Color(59,72,136));
        }

        void setCount(int count){
            this.count=count;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int cx=getWidth()/2-2;
            g2.setColor(getForeground());
            Area bell=new Area(new Ellipse2D.Double(cx-9,9,18,18));
            bell.add(new Area(new Polygon(new int[]{cx-9,cx+9,cx+13,cx-13},new int[]{18,18,32,32},4)));
            g2.fill(bell);
            g2.fill(new RoundRectangle2D.Double(cx-15,31,30,4,4,4));
            g2.fill(new Ellipse2D.Double(cx-3.5,35,7,6));
            g2.fill(new Ellipse2D.Double(cx-2,5,4,5));
            if (count>0){
                int size=20;
                int bx=cx+6;
                int by=2;
                g2.setColor(new Color(214,48,49));
                g2.fill(new Ellipse2D.Double(bx,by,size,size));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Times New Roman", Font.BOLD,12));
                String text=count>9 ? "9+" : String.valueOf(count);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(text,bx+(size-fm.stringWidth(text))/2,by+(size+fm.getAscent()-fm.getDescent())/2);
            }
            g2.dispose();
        }
    }

    private ArrayList<String[]> buildNotifications(){
        ArrayList<String[]> list=new ArrayList<>();
        DefaultTableModel exams=new DefaultTableModel(0,4);
        fill(exams,"SELECT c.code, c.name, DATE_FORMAT(e.exam_date,'%a %d %b'), TIME_FORMAT(e.start_time,'%H:%i') "
                        +"FROM exam_timetable e JOIN course_unit c ON e.course_code = c.code "
                        +"WHERE c.home_dept = ? AND e.exam_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 14 DAY) "
                        +"ORDER BY e.exam_date, e.start_time LIMIT 5",4,
                new Object[][]{
                        {"COMP 101","Introduction to Computer Science","Mon 07 Dec","09:00"},
                        {"COMP 102","Programming Fundamentals","Mon 07 Dec","14:00"}},
                DeptId);
        for (int i=0;i<exams.getRowCount();i++){
            list.add(new String[]{"Exam: "+exams.getValueAt(i,0)+" "+exams.getValueAt(i,1)+", "+exams.getValueAt(i,2)+" at "+exams.getValueAt(i,3),"exam",String.valueOf(exams.getValueAt(i,0))});
        }
        int unread=count("SELECT COUNT(*) FROM message WHERE receiverId = ? AND is_read = 0",3,hodId());
        if (unread>0){
            list.add(new String[]{unread+" unread "+(unread==1 ? "message" : "messages"),"inbox",""});
        }
        int pending=count("SELECT COUNT(*) FROM complaint WHERE staffId = ? AND status = 'Pending'",5,hodId());
        if (pending>0){
            list.add(new String[]{pending+" student "+(pending==1 ? "complaint" : "complaints")+" waiting for your reply","complaints",""});
        }
        DefaultTableModel pay=new DefaultTableModel(0,1);
        fill(pay,"SELECT DATE_FORMAT(pay_month,'%M %Y') FROM payslip WHERE staffId = ? AND paid_on IS NULL ORDER BY pay_month DESC LIMIT 1",1,
                new Object[][]{{"December 2026"}},
                hodId());
        if (pay.getRowCount()>0){
            list.add(new String[]{pay.getValueAt(0,0)+" salary is pending","salary",""});
        }
        return list;
    }

    private void updateDbStatus(){
        try (Connection con=DBConnection.getConnection()){
            dbStatusLabel.setText(" ");
        } catch (SQLException ex){
            dbFailed(ex);
            dbStatusLabel.setText("<html><font color='#c0392b'>Database not connected, showing sample data</font></html>");
        }
    }

    private String updateProblem(){
        if (lastDbError==null){
            return "the record was not found or you are not assigned to that course unit.";
        }
        return lastDbError;
    }

    private void refreshBell(){
        updateDbStatus();
        notifications=buildNotifications();
        bellButton.setCount(notifications.size());
    }

    private void openNotification(String[] note){
        String type=note[1];
        if (type.equals("exam")){
            yearFilter.setSelectedIndex(0);
            semFilter.setSelectedIndex(0);
            showPanel("Timetable");
            for (int i=0;i<courseFilter.getItemCount();i++){
                if (courseFilter.getItemAt(i).startsWith(note[2]+" : ")){
                    courseFilter.setSelectedIndex(i);
                    break;
                }
            }
            loadTimetable();
        } else if (type.equals("inbox")){
            showPanel("Messages");
            messageTabs.setSelectedIndex(1);
            for (int i=0;i<msgModel.getRowCount();i++){
                if ("Unread".equals(msgModel.getValueAt(i,4))){
                    msgTable.setRowSelectionInterval(i,i);
                    msgTable.scrollRectToVisible(msgTable.getCellRect(i,0,true));
                    break;
                }
            }
        } else if (type.equals("complaints")){
            showPanel("Messages");
            messageTabs.setSelectedIndex(0);
            complaintStatusBox.setSelectedItem("Pending");
            if (complaintModel.getRowCount()>0){
                complaintTable.setRowSelectionInterval(0,0);
            }
        } else {
            showPanel("Salary");
            for (int i=0;i<salaryModel.getRowCount();i++){
                if ("Pending".equals(salaryModel.getValueAt(i,5))){
                    salaryTable.setRowSelectionInterval(i,i);
                    break;
                }
            }
        }
    }

    private void showNotifications(){
        refreshBell();
        Color menuBg=darkMode ? new Color(28,33,60) : new Color(248,245,237);
        Color menuFg=darkMode ? new Color(230,235,245) : new Color(59,72,136);
        JPopupMenu menu=new JPopupMenu();
        menu.setBackground(menuBg);

        JMenuItem header=new JMenuItem("Upcoming Activities ("+notifications.size()+")");
        header.setEnabled(false);
        header.setOpaque(true);
        header.setBackground(menuBg);
        header.setFont(new Font("Times New Roman", Font.BOLD,15));
        menu.add(header);
        menu.addSeparator();

        if (notifications.isEmpty()){
            JMenuItem none=new JMenuItem("You are all caught up");
            none.setEnabled(false);
            none.setOpaque(true);
            none.setBackground(menuBg);
            none.setFont(new Font("Times New Roman", Font.PLAIN,15));
            menu.add(none);
        }
        for (String[] note:notifications){
            JMenuItem item=new JMenuItem(note[0]);
            item.setOpaque(true);
            item.setBackground(menuBg);
            item.setForeground(menuFg);
            item.setFont(new Font("Times New Roman", Font.PLAIN,15));
            item.addActionListener(e -> openNotification(note));
            menu.add(item);
        }
        menu.show(bellButton,bellButton.getWidth()-menu.getPreferredSize().width,bellButton.getHeight());
    }

    private String hodId(){
        if (hodStaffId!=null){
            return hodStaffId;
        }
        hodStaffId="ST001";
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement("SELECT hod FROM department WHERE DeptId = ?")){
            ps.setString(1,DeptId);
            try (ResultSet rs=ps.executeQuery()){
                if (rs.next() && rs.getString(1)!=null){
                    hodStaffId=rs.getString(1);
                }
            }
        } catch (SQLException ex){
            dbFailed(ex);
        }
        return hodStaffId;
    }

    private boolean update(String sql, String... params){
        lastDbError=null;
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement(sql)){
            for (int i=0;i<params.length;i++){
                ps.setString(i+1,params[i]);
            }
            return ps.executeUpdate()>0;
        } catch (SQLException ex){
            dbFailed(ex);
            lastDbError=ex.getMessage();
            return false;
        }
    }

    private JTextArea newTextArea(boolean editable){
        JTextArea area=new JTextArea();
        area.setEditable(editable);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Times New Roman", Font.PLAIN,15));
        area.setMargin(new Insets(8,8,8,8));
        return area;
    }

    private JScrollPane titledScroll(JComponent view, String title){
        JScrollPane scroll=new JScrollPane(view);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        scroll.setBackground(new Color(248,245,237));
        return scroll;
    }

    private class MarksCellRenderer extends javax.swing.table.DefaultTableCellRenderer{
        MarksCellRenderer(){
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
            Component c=super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,column);
            if (!isSelected){
                c.setBackground(darkMode ? new Color(36,44,82) : new Color(230,236,252));
            }
            return c;
        }
    }

    private JPanel buildMarksPanel(){
        marksCourseBox=new JComboBox<>();
        marksCourseBox.setPreferredSize(new Dimension(380,30));
        marksCourseBox.addActionListener(e -> {
            if (!loadingMarks){
                loadMarks();
            }
        });

        JButton loadBtn=styledButton("Reload");
        loadBtn.addActionListener(e -> loadMarks());
        JButton saveBtn=styledButton("Save Marks");
        saveBtn.addActionListener(e -> saveMarks());
        JButton exportBtn=styledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportTable(marksModel,"marks_sheet.csv"));

        marksSummary=new JLabel(" ");
        marksSummary.setFont(new Font("Times New Roman", Font.BOLD,16));
        marksSummary.setForeground(new Color(59,72,136));

        marksModel=new DefaultTableModel(new String[]{"Student No","Registration No","Name","CAT (30)","Exam (70)","Total (100)","Grade"},0){
            @Override
            public boolean isCellEditable(int row, int column){
                return column==3 || column==4;
            }

            @Override
            public void setValueAt(Object value, int row, int column){
                super.setValueAt(value,row,column);
                if (column==3 || column==4){
                    refreshTotal(row);
                    if (!loadingMarks){
                        changedRows.add(row);
                    }
                }
            }
        };
        marksTable=styledTable(marksModel);
        marksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        marksTable.setSurrendersFocusOnKeystroke(true);

        MarksCellRenderer markRenderer=new MarksCellRenderer();
        JTextField editorField=new JTextField();
        editorField.setHorizontalAlignment(SwingConstants.CENTER);
        editorField.setFont(new Font("Times New Roman", Font.PLAIN,15));
        editorField.addFocusListener(new FocusAdapter(){
            @Override
            public void focusGained(FocusEvent e){
                SwingUtilities.invokeLater(() -> editorField.selectAll());
            }
        });
        DefaultCellEditor markEditor=new DefaultCellEditor(editorField);
        markEditor.setClickCountToStart(1);
        for (int col=3;col<=4;col++){
            marksTable.getColumnModel().getColumn(col).setCellRenderer(markRenderer);
            marksTable.getColumnModel().getColumn(col).setCellEditor(markEditor);
        }

        JPanel panel=buildTablePanel("Enter Marks",marksTable,new JLabel("Course Unit:"),marksCourseBox,loadBtn,saveBtn,exportBtn);
        panel.add(marksSummary, BorderLayout.SOUTH);
        return panel;
    }

    private void loadMarksCourses(){
        loadingMarks=true;
        marksCourseBox.removeAllItems();
        String sql="SELECT c.code, c.name FROM course_unit c JOIN teaching_assignment ta ON ta.course_code = c.code "
                +"WHERE ta.staffId = ? ORDER BY SUBSTRING(c.code,6,1), c.semester, c.code";
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement(sql)){
            ps.setString(1,hodId());
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()){
                    marksCourseBox.addItem(rs.getString(1)+" : "+rs.getString(2));
                }
            }
        } catch (SQLException ex){
            dbFailed(ex);
            marksCourseBox.addItem("COMP 301 : Data Structures and Algorithms");
            marksCourseBox.addItem("COMP 201 : Object Oriented Programming I");
        }
        loadingMarks=false;
    }

    private void loadMarks(){
        String code=selectedCode(marksCourseBox);
        loadingMarks=true;
        changedRows.clear();
        if (code==null){
            marksModel.setRowCount(0);
            marksSummary.setText("You are not assigned to any course unit");
            loadingMarks=false;
            return;
        }
        fill(marksModel,"SELECT s.studentNo, s.registrationNo, s.name, r.courseWork, r.exam "
                        +"FROM results r JOIN student s ON r.studentNo = s.studentNo "
                        +"WHERE r.code = ? ORDER BY s.registrationNo",5,
                new Object[][]{
                        {"S076","IN13/00001/24","Student One","24","52"},
                        {"S077","IN13/00002/24","Student Two","19","47"},
                        {"S078","IN13/00003/24","Student Three","27","61"}},
                code);
        for (int i=0;i<marksModel.getRowCount();i++){
            refreshTotal(i);
        }
        loadingMarks=false;
    }

    private Integer markValue(Object value){
        if (value==null){
            return null;
        }
        String text=value.toString().trim();
        if (text.isEmpty()){
            return null;
        }
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException ex){
            return null;
        }
    }

    private boolean validMark(Object value, int max){
        if (value==null || value.toString().trim().isEmpty()){
            return true;
        }
        Integer mark=markValue(value);
        return mark!=null && mark>=0 && mark<=max;
    }

    private String grade(int total){
        if (total>=70){
            return "A";
        }
        if (total>=60){
            return "B";
        }
        if (total>=50){
            return "C";
        }
        if (total>=40){
            return "D";
        }
        return "F";
    }

    private void refreshTotal(int row){
        Integer cat=markValue(marksModel.getValueAt(row,3));
        Integer exam=markValue(marksModel.getValueAt(row,4));
        if (cat==null && exam==null){
            marksModel.setValueAt("",row,5);
            marksModel.setValueAt("",row,6);
        } else {
            int total=(cat==null ? 0 : cat)+(exam==null ? 0 : exam);
            marksModel.setValueAt(String.valueOf(total),row,5);
            marksModel.setValueAt(grade(total),row,6);
        }
        updateMarksSummary();
    }

    private void updateMarksSummary(){
        int marked=0;
        int sum=0;
        int highest=-1;
        int lowest=101;
        for (int i=0;i<marksModel.getRowCount();i++){
            Integer total=markValue(marksModel.getValueAt(i,5));
            if (total!=null){
                marked++;
                sum+=total;
                highest=Math.max(highest,total);
                lowest=Math.min(lowest,total);
            }
        }
        if (marked==0){
            marksSummary.setText("No marks entered yet");
        } else {
            marksSummary.setText("Students: "+marksModel.getRowCount()+"     Marked: "+marked+"     Average: "+String.format("%.1f",sum/(double) marked)+"     Highest: "+highest+"     Lowest: "+lowest);
        }
    }

    private void saveMarks(){
        if (marksTable.isEditing()){
            marksTable.getCellEditor().stopCellEditing();
        }
        String code=selectedCode(marksCourseBox);
        if (code==null){
            JOptionPane.showMessageDialog(this,"Choose a course unit first");
            return;
        }
        if (changedRows.isEmpty()){
            JOptionPane.showMessageDialog(this,"There are no changes to save");
            return;
        }
        for (int row:changedRows){
            if (!validMark(marksModel.getValueAt(row,3),30) || !validMark(marksModel.getValueAt(row,4),70)){
                JOptionPane.showMessageDialog(this,"Marks must be whole numbers: CAT from 0 to 30 and Exam from 0 to 70. Check "+marksModel.getValueAt(row,1));
                return;
            }
        }
        int saved=0;
        boolean failed=false;
        for (int row:changedRows){
            Integer cat=markValue(marksModel.getValueAt(row,3));
            Integer exam=markValue(marksModel.getValueAt(row,4));
            String catText=cat==null ? null : String.valueOf(cat);
            String examText=exam==null ? null : String.valueOf(exam);
            if (update("UPDATE results r JOIN teaching_assignment ta ON ta.course_code = r.code SET r.courseWork = ?, r.exam = ? WHERE r.studentNo = ? AND r.code = ? AND ta.staffId = ?",
                    catText,examText,String.valueOf(marksModel.getValueAt(row,0)),code,hodId())){
                saved++;
            } else {
                failed=true;
            }
        }
        if (failed){
            JOptionPane.showMessageDialog(this,saved+" saved. Some marks could not be saved: "+updateProblem());
        } else {
            JOptionPane.showMessageDialog(this,"Marks saved for "+saved+(saved==1 ? " student" : " students"));
            loadMarks();
        }
    }

    private JPanel buildMessagePanel(){
        JPanel panel=new JPanel(new BorderLayout(10,10));
        panel.setBackground(new Color(248,245,237));
        panel.setBorder(new EmptyBorder(25,25,25,25));

        JLabel title=new JLabel("Messages");
        title.setFont(new Font("Times New Roman", Font.BOLD,26));
        title.setForeground(new Color(59,72,136));
        panel.add(title, BorderLayout.NORTH);

        JTabbedPane tabs=new JTabbedPane();
        messageTabs=tabs;
        tabs.setFont(new Font("Times New Roman", Font.BOLD,15));
        tabs.setBackground(new Color(248,245,237));
        tabs.addTab("Student Complaints",buildComplaintTab());
        tabs.addTab("Lecturer Inbox",buildInboxTab());
        tabs.addTab("Send Message",buildComposeTab());
        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildComplaintTab(){
        JPanel tab=new JPanel(new BorderLayout(10,10));
        tab.setBackground(new Color(248,245,237));
        tab.setBorder(new EmptyBorder(15,15,15,15));

        complaintStatusBox=new JComboBox<>(new String[]{"All","Pending","Resolved"});
        complaintStatusBox.setPreferredSize(new Dimension(120,30));
        complaintStatusBox.addActionListener(e -> loadComplaints());
        JButton refreshBtn=styledButton("Refresh");
        refreshBtn.addActionListener(e -> loadComplaints());

        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        controls.setBackground(new Color(248,245,237));
        controls.add(new JLabel("Status:"));
        controls.add(complaintStatusBox);
        controls.add(refreshBtn);

        complaintText=newTextArea(false);
        replyArea=newTextArea(true);
        complaintModel=readOnlyModel(new String[]{"ID","Date","Registration No","Student","Course","Status","Complaint","Reply"});
        complaintTable=styledTable(complaintModel);
        complaintTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        complaintTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()){
                showComplaint();
            }
        });

        JButton replyBtn=styledButton("Send Reply");
        replyBtn.addActionListener(e -> sendReply());

        JPanel textRow=new JPanel(new GridLayout(1,2,10,0));
        textRow.setBackground(new Color(248,245,237));
        textRow.add(titledScroll(complaintText,"Complaint"));
        textRow.add(titledScroll(replyArea,"Your Reply"));

        JPanel buttonRow=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,5));
        buttonRow.setBackground(new Color(248,245,237));
        buttonRow.add(replyBtn);

        JPanel bottom=new JPanel(new BorderLayout());
        bottom.setBackground(new Color(248,245,237));
        bottom.add(textRow, BorderLayout.CENTER);
        bottom.add(buttonRow, BorderLayout.SOUTH);

        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(complaintTable), bottom);
        split.setResizeWeight(0.5);
        split.setBorder(null);

        tab.add(controls, BorderLayout.NORTH);
        tab.add(split, BorderLayout.CENTER);
        return tab;
    }

    private void loadComplaints(){
        String status=complaintStatusBox.getSelectedItem().toString();
        ArrayList<String> params=new ArrayList<>();
        params.add(hodId());
        String sql="SELECT c.complaintId, DATE_FORMAT(c.submitted_at,'%Y-%m-%d'), s.registrationNo, s.name, c.course_code, c.status, c.message, IFNULL(c.reply,'') "
                +"FROM complaint c JOIN student s ON c.studentNo = s.studentNo "
                +"WHERE c.staffId = ? ";
        if (!status.equals("All")){
            sql+="AND c.status = ? ";
            params.add(status);
        }
        sql+="ORDER BY c.submitted_at DESC";
        fill(complaintModel,sql,8,new Object[][]{
                        {"1","2026-12-03","IN13/00005/24","Student Five","COMP 301","Pending","My coursework mark looks lower than what was announced in class. Please review my script.",""},
                        {"2","2026-12-01","IN13/00012/24","Student Twelve","COMP 301","Resolved","I could not see my CAT mark on the portal.","The mark has been uploaded. Please check again."}},
                params.toArray(new String[0]));
        showComplaint();
    }

    private void showComplaint(){
        int row=complaintTable.getSelectedRow();
        if (row<0){
            complaintText.setText("");
            replyArea.setText("");
            return;
        }
        complaintText.setText(String.valueOf(complaintModel.getValueAt(row,6)));
        Object reply=complaintModel.getValueAt(row,7);
        replyArea.setText(reply==null ? "" : reply.toString());
    }

    private void sendReply(){
        int row=complaintTable.getSelectedRow();
        if (row<0){
            JOptionPane.showMessageDialog(this,"Select a complaint first");
            return;
        }
        String reply=replyArea.getText().trim();
        if (reply.isEmpty()){
            JOptionPane.showMessageDialog(this,"Type a reply first");
            return;
        }
        String id=String.valueOf(complaintModel.getValueAt(row,0));
        if (update("UPDATE complaint SET reply = ?, status = 'Resolved', replied_at = NOW() WHERE complaintId = ? AND staffId = ?",reply,id,hodId())){
            JOptionPane.showMessageDialog(this,"Reply sent to the student");
            loadComplaints();
            refreshBell();
        } else {
            JOptionPane.showMessageDialog(this,"The reply could not be saved: "+updateProblem());
        }
    }

    private JPanel buildInboxTab(){
        JPanel tab=new JPanel(new BorderLayout(10,10));
        tab.setBackground(new Color(248,245,237));
        tab.setBorder(new EmptyBorder(15,15,15,15));

        JButton refreshBtn=styledButton("Refresh");
        refreshBtn.addActionListener(e -> loadInbox());
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        controls.setBackground(new Color(248,245,237));
        controls.add(refreshBtn);

        msgBody=newTextArea(false);
        msgModel=readOnlyModel(new String[]{"ID","Date","From","Subject","Status","Message"});
        msgTable=styledTable(msgModel);
        msgTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        msgTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()){
                showMessage();
            }
        });

        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(msgTable), titledScroll(msgBody,"Message"));
        split.setResizeWeight(0.5);
        split.setBorder(null);

        tab.add(controls, BorderLayout.NORTH);
        tab.add(split, BorderLayout.CENTER);
        return tab;
    }

    private void loadInbox(){
        String sql="SELECT m.messageId, DATE_FORMAT(m.sent_at,'%Y-%m-%d %H:%i'), st.name, m.subject, IF(m.is_read = 1,'Read','Unread'), m.body "
                +"FROM message m JOIN staff st ON m.senderId = st.staffId "
                +"WHERE m.receiverId = ? ORDER BY m.sent_at DESC";
        fill(msgModel,sql,6,new Object[][]{
                        {"1","2026-12-04 10:15","Dr. Samuel Kiprono Chebet","Invigilation availability","Unread","I am available to invigilate on the first week of exams. Please share the roster."},
                        {"2","2026-12-02 15:40","Dr. Esther Akinyi Odhiambo","Venue change request","Read","Could COMP 310 move to a larger hall? The class has grown."}},
                hodId());
        showMessage();
    }

    private void showMessage(){
        int row=msgTable.getSelectedRow();
        if (row<0){
            msgBody.setText("");
            return;
        }
        msgBody.setText(String.valueOf(msgModel.getValueAt(row,5)));
        if ("Unread".equals(msgModel.getValueAt(row,4))){
            if (update("UPDATE message SET is_read = 1 WHERE messageId = ? AND receiverId = ?",String.valueOf(msgModel.getValueAt(row,0)),hodId())){
                msgModel.setValueAt("Read",row,4);
                refreshBell();
            }
        }
    }

    private JPanel buildComposeTab(){
        JPanel tab=new JPanel(new BorderLayout(10,10));
        tab.setBackground(new Color(248,245,237));
        tab.setBorder(new EmptyBorder(15,15,15,15));

        composeBox=new JComboBox<>();
        composeBox.setPreferredSize(new Dimension(360,30));
        subjectField=new JTextField(40);
        subjectField.setPreferredSize(new Dimension(360,30));
        composeBody=newTextArea(true);

        JPanel toRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        toRow.setBackground(new Color(248,245,237));
        toRow.add(new JLabel("To:"));
        toRow.add(composeBox);

        JPanel subjectRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        subjectRow.setBackground(new Color(248,245,237));
        subjectRow.add(new JLabel("Subject:"));
        subjectRow.add(subjectField);

        JPanel top=new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(new Color(248,245,237));
        top.add(toRow);
        top.add(subjectRow);

        JButton sendBtn=styledButton("Send Message");
        sendBtn.addActionListener(e -> sendMessage());
        JPanel buttonRow=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,5));
        buttonRow.setBackground(new Color(248,245,237));
        buttonRow.add(sendBtn);

        tab.add(top, BorderLayout.NORTH);
        tab.add(titledScroll(composeBody,"Message"), BorderLayout.CENTER);
        tab.add(buttonRow, BorderLayout.SOUTH);
        return tab;
    }

    private void loadComposeTo(){
        composeBox.removeAllItems();
        composeIds.clear();
        composeBox.addItem("All Lecturers in the Department");
        composeIds.add(null);
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement("SELECT staffId, name FROM staff WHERE deptId = ? AND staffId <> ? ORDER BY name")){
            ps.setString(1,DeptId);
            ps.setString(2,hodId());
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()){
                    composeIds.add(rs.getString(1));
                    composeBox.addItem(rs.getString(2));
                }
            }
        } catch (SQLException ex){
            dbFailed(ex);
            composeIds.add("ST002");
            composeBox.addItem("Dr. Samuel Kiprono Chebet");
            composeIds.add("ST003");
            composeBox.addItem("Dr. Esther Akinyi Odhiambo");
        }
    }

    private void sendMessage(){
        String subject=subjectField.getText().trim();
        String body=composeBody.getText().trim();
        if (subject.isEmpty() || body.isEmpty()){
            JOptionPane.showMessageDialog(this,"Enter a subject and a message");
            return;
        }
        int index=composeBox.getSelectedIndex();
        ArrayList<String> targets=new ArrayList<>();
        if (index<=0){
            targets.addAll(composeIds.subList(1,composeIds.size()));
        } else {
            targets.add(composeIds.get(index));
        }
        boolean ok=!targets.isEmpty();
        for (String id:targets){
            if (!update("INSERT INTO message (senderId, receiverId, subject, body) VALUES (?, ?, ?, ?)",hodId(),id,subject,body)){
                ok=false;
            }
        }
        if (ok){
            JOptionPane.showMessageDialog(this,"Message sent");
            subjectField.setText("");
            composeBody.setText("");
        } else {
            JOptionPane.showMessageDialog(this,"The message could not be sent: "+updateProblem());
        }
    }

    private JPanel buildSalaryPanel(){
        JPanel panel=new JPanel(new BorderLayout(10,20));
        panel.setBackground(new Color(248,245,237));
        panel.setBorder(new EmptyBorder(25,25,25,25));

        JLabel title=new JLabel("My Salary");
        title.setFont(new Font("Times New Roman", Font.BOLD,26));
        title.setForeground(new Color(59,72,136));
        JPanel titleRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        titleRow.setBackground(new Color(248,245,237));
        titleRow.add(title);

        basicLabel=new JLabel("KES 0",SwingConstants.CENTER);
        allowanceLabel=new JLabel("KES 0",SwingConstants.CENTER);
        deductionLabel=new JLabel("KES 0",SwingConstants.CENTER);
        netLabel=new JLabel("KES 0",SwingConstants.CENTER);

        JPanel stats=new JPanel(new GridLayout(1,4,20,0));
        stats.setBackground(new Color(248,245,237));
        stats.add(buildStatCard("Basic Salary",basicLabel));
        stats.add(buildStatCard("Allowances",allowanceLabel));
        stats.add(buildStatCard("Deductions",deductionLabel));
        stats.add(buildStatCard("Net Pay",netLabel));
        for (JLabel l:new JLabel[]{basicLabel,allowanceLabel,deductionLabel,netLabel}){
            l.setFont(new Font("Times New Roman", Font.BOLD,30));
        }

        JButton viewBtn=styledButton("View Payslip");
        viewBtn.addActionListener(e -> viewPayslip());
        JButton exportBtn=styledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportTable(salaryModel,"payslip_history.csv"));
        JPanel buttonRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        buttonRow.setBackground(new Color(248,245,237));
        buttonRow.add(viewBtn);
        buttonRow.add(exportBtn);

        JPanel top=new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(new Color(248,245,237));
        top.add(titleRow);
        top.add(Box.createRigidArea(new Dimension(0,10)));
        top.add(stats);
        top.add(Box.createRigidArea(new Dimension(0,10)));
        top.add(buttonRow);

        salaryModel=readOnlyModel(new String[]{"Month","Basic Salary","Allowances","Deductions","Net Pay","Status"});
        salaryTable=styledTable(salaryModel);
        salaryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(top, BorderLayout.NORTH);
        panel.add(titledScroll(salaryTable,"Payslip History"), BorderLayout.CENTER);
        return panel;
    }

    private void loadSalary(){
        DefaultTableModel latest=new DefaultTableModel(0,4);
        fill(latest,"SELECT CONCAT('KES ',FORMAT(basic,0)), CONCAT('KES ',FORMAT(allowances,0)), CONCAT('KES ',FORMAT(deductions,0)), CONCAT('KES ',FORMAT(net_pay,0)) "
                        +"FROM payslip WHERE staffId = ? ORDER BY pay_month DESC LIMIT 1",4,
                new Object[][]{{"KES 245,000","KES 85,000","KES 96,420","KES 233,580"}},
                hodId());
        if (latest.getRowCount()>0){
            basicLabel.setText(String.valueOf(latest.getValueAt(0,0)));
            allowanceLabel.setText(String.valueOf(latest.getValueAt(0,1)));
            deductionLabel.setText(String.valueOf(latest.getValueAt(0,2)));
            netLabel.setText(String.valueOf(latest.getValueAt(0,3)));
        }
        fill(salaryModel,"SELECT DATE_FORMAT(pay_month,'%M %Y'), CONCAT('KES ',FORMAT(basic,0)), CONCAT('KES ',FORMAT(allowances,0)), CONCAT('KES ',FORMAT(deductions,0)), CONCAT('KES ',FORMAT(net_pay,0)), "
                        +"IF(paid_on IS NULL,'Pending',CONCAT('Paid ',DATE_FORMAT(paid_on,'%d %b %Y'))) "
                        +"FROM payslip WHERE staffId = ? ORDER BY pay_month DESC",6,
                new Object[][]{
                        {"December 2026","KES 245,000","KES 85,000","KES 96,420","KES 233,580","Pending"},
                        {"November 2026","KES 245,000","KES 85,000","KES 96,420","KES 233,580","Paid 30 Nov 2026"},
                        {"October 2026","KES 245,000","KES 85,000","KES 96,420","KES 233,580","Paid 30 Oct 2026"}},
                hodId());
    }

    private void viewPayslip(){
        int row=salaryTable.getSelectedRow();
        if (row<0){
            JOptionPane.showMessageDialog(this,"Select a month first");
            return;
        }
        String text="PAYSLIP\n\nName: Dr. "+username
                +"\nDepartment: "+deptName()
                +"\nMonth: "+salaryModel.getValueAt(row,0)
                +"\n\nBasic Salary: "+salaryModel.getValueAt(row,1)
                +"\nAllowances: "+salaryModel.getValueAt(row,2)
                +"\nDeductions: "+salaryModel.getValueAt(row,3)
                +"\nNet Pay: "+salaryModel.getValueAt(row,4)
                +"\nStatus: "+salaryModel.getValueAt(row,5);
        JOptionPane.showMessageDialog(this,text,"Payslip",JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleTheme(){
        darkMode=!darkMode;
        prefs.putBoolean("darkMode",darkMode);
        applyTheme();
        updateThemeButton();
    }

    private void updateThemeButton(){
        themeButton.setText("<html><center>"+(darkMode ? "Light Mode" : "Dark Mode")+"</center></html>");
    }

    private void applyTheme(){
        if (!themeCaptured){
            captureTheme(getContentPane());
            themeCaptured=true;
        }
        recolor(getContentPane());
        repaint();
    }

    private void captureTheme(Component c){
        if (c instanceof JComponent){
            JComponent jc=(JComponent) c;
            jc.putClientProperty("lightBg",jc.getBackground());
            jc.putClientProperty("lightFg",jc.getForeground());
        }
        if (c instanceof Container){
            for (Component child:((Container) c).getComponents()){
                captureTheme(child);
            }
        }
    }

    private void recolor(Component c){
        if (c instanceof JComponent){
            JComponent jc=(JComponent) c;
            Color bg=themeBg((Color) jc.getClientProperty("lightBg"));
            Color fg=themeFg((Color) jc.getClientProperty("lightFg"));
            jc.setBackground(bg);
            jc.setForeground(fg);
            if (jc instanceof JTextComponent){
                ((JTextComponent) jc).setCaretColor(fg);
            }
            if (jc.getBorder() instanceof TitledBorder){
                ((TitledBorder) jc.getBorder()).setTitleColor(darkMode ? new Color(204,214,241) : new Color(59,72,136));
            }
        }
        if (c instanceof JTable){
            JTable t=(JTable) c;
            t.setGridColor(darkMode ? new Color(59,72,136) : new Color(204,214,241));
            t.setSelectionBackground(darkMode ? new Color(59,72,136) : new Color(204,214,241));
            t.setSelectionForeground(darkMode ? Color.WHITE : new Color(59,72,136));
        }
        if (c instanceof Container){
            for (Component child:((Container) c).getComponents()){
                recolor(child);
            }
        }
    }

    private double brightness(Color c){
        return (0.299*c.getRed()+0.587*c.getGreen()+0.114*c.getBlue())/255.0;
    }

    private Color themeBg(Color original){
        if (original==null || !darkMode){
            return original;
        }
        if (original.equals(new Color(248,245,237))){
            return new Color(20,24,44);
        }
        if (original.equals(new Color(59,72,136))){
            return new Color(45,55,105);
        }
        if (original.equals(new Color(204,214,241))){
            return new Color(59,72,136);
        }
        if (brightness(original)>0.85){
            return new Color(28,33,60);
        }
        return original;
    }

    private Color themeFg(Color original){
        if (original==null || !darkMode){
            return original;
        }
        if (original.equals(new Color(59,72,136)) || original.equals(new Color(204,214,241))){
            return new Color(204,214,241);
        }
        if (original.equals(Color.WHITE)){
            return Color.WHITE;
        }
        if (brightness(original)<0.35){
            return new Color(230,235,245);
        }
        return original;
    }

    private boolean dbWarned=false;

    private void dbFailed(SQLException ex){
        if (!dbWarned){
            dbWarned=true;
            System.err.println("Database connection failed, showing sample data: "+ex.getMessage());
        }
    }

    private DefaultTableModel readOnlyModel(String[] columns){
        return new DefaultTableModel(columns,0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
    }

    private JButton styledButton(String text){
        JButton b=new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(59,72,136));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Times New Roman", Font.BOLD,14));
        return b;
    }

    private JTable styledTable(DefaultTableModel model){
        JTable t=new JTable(model);
        t.setRowHeight(26);
        t.setFont(new Font("Times New Roman", Font.PLAIN,14));
        t.getTableHeader().setFont(new Font("Times New Roman", Font.BOLD,14));
        t.getTableHeader().setBackground(new Color(59,72,136));
        t.getTableHeader().setForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        t.setGridColor(new Color(204,214,241));
        t.setSelectionBackground(new Color(204,214,241));
        t.setSelectionForeground(new Color(59,72,136));
        return t;
    }

}
