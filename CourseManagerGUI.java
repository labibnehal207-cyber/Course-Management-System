
import java.awt.*;
import java.awt.event.*; // For the WindowListener
import java.io.*;        // For File Saving
import java.util.ArrayList;
import java.util.Scanner;   // For File Loading
import javax.swing.*;

public class CourseManagerGUI extends JFrame {
    private JTextField txtCourseName, txtCourseCode, txtCourseType, txtCourseNum, txtCourseCredit;
    private JTextField txtProfName, txtProfID, txtStudentName, txtStudentID, txtSemester;
    private JTextArea displayArea;
    
    private Course currentCourse;
    private ArrayList<Course> allCourses = new ArrayList<>();

    // The address you requested
    private final String FILE_PATH = "F:\\Java\\Academic Practice\\Term Project\\Course management System\\data.txt";

    public CourseManagerGUI() {
        // --- WINDOW SETUP ---
        setTitle("Full Course Management System");
        setSize(850, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- THE 3RD PART: LOADING & SAVING LOGIC ---
        // 1. Load data as soon as the window is created
        loadDataFromFile(); 

        // 2. Set the program to save data when the user clicks 'X'
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveDataToFile();
            }
        });

        // --- UI PANELS ---
        setupUI();
    }

    private void setupUI() {
        // --- TOP PANEL (COURSE INFO) ---
        JPanel coursePanel = new JPanel(new GridLayout(4, 2, 5, 5));
        coursePanel.setBorder(BorderFactory.createTitledBorder("Step 1: Course Info"));
        
        coursePanel.add(new JLabel(" Course Name:"));
        txtCourseName = new JTextField();
        coursePanel.add(txtCourseName);

        coursePanel.add(new JLabel(" Course Code:"));
        txtCourseCode = new JTextField();
        coursePanel.add(txtCourseCode);

        coursePanel.add(new JLabel(" Type (Theory/Lab):"));
        txtCourseType = new JTextField();
        coursePanel.add(txtCourseType);

        JButton btnInit = new JButton("Initialize Course");
        coursePanel.add(btnInit);
        
        JPanel row4 = new JPanel(new GridLayout(1, 4));
        row4.add(new JLabel(" Course #:"));
        txtCourseNum = new JTextField(); txtCourseNum.setEditable(false);
        row4.add(txtCourseNum);
        row4.add(new JLabel(" Credits:"));
        txtCourseCredit = new JTextField(); txtCourseCredit.setEditable(false);
        row4.add(txtCourseCredit);
        coursePanel.add(row4);

        // --- MIDDLE PANEL (PERSONNEL) ---
        JPanel entryPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        
        JPanel profPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        profPanel.setBorder(BorderFactory.createTitledBorder("Step 2: Professors"));
        profPanel.add(new JLabel(" Prof Name:"));
        txtProfName = new JTextField(); profPanel.add(txtProfName);
        profPanel.add(new JLabel(" ID:"));
        txtProfID = new JTextField(); profPanel.add(txtProfID);
        JButton btnAddProf = new JButton("Add Professor");
        profPanel.add(btnAddProf);

        JPanel studPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        studPanel.setBorder(BorderFactory.createTitledBorder("Step 3: Students"));
        studPanel.add(new JLabel(" Name:"));
        txtStudentName = new JTextField(); studPanel.add(txtStudentName);
        studPanel.add(new JLabel(" ID:"));
        txtStudentID = new JTextField(); studPanel.add(txtStudentID);
        studPanel.add(new JLabel(" Semester:"));
        txtSemester = new JTextField(); studPanel.add(txtSemester);
        JButton btnAddStudent = new JButton("Add Student");
        studPanel.add(btnAddStudent);

        entryPanel.add(profPanel);
        entryPanel.add(studPanel);

        // --- BOTTOM PANEL (DISPLAY & REPORT) ---
        displayArea = new JTextArea(20, 50);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(displayArea);

        JButton btnShowAll = new JButton("SHOW FULL DETAILS (ALL COURSES)");
        btnShowAll.setFont(new Font("Arial", Font.BOLD, 14));

        // --- BUTTON ACTIONS ---
        btnInit.addActionListener(e -> {
            currentCourse = new Course(txtCourseName.getText(), txtCourseCode.getText(), txtCourseType.getText());
            allCourses.add(currentCourse);
            txtCourseNum.setText(String.valueOf(currentCourse.getCourseNumber()));
            txtCourseCredit.setText(String.valueOf(currentCourse.getCredits()));
            updateDisplay();
        });

        btnAddProf.addActionListener(e -> {
            if (currentCourse != null) {
                int id = Integer.parseInt(txtProfID.getText());
                currentCourse.addProfessor(new Professor(id, txtProfName.getText()));
                txtProfName.setText(""); txtProfID.setText("");
                updateDisplay();
            }
        });

        btnAddStudent.addActionListener(e -> {
            if (currentCourse != null) {
                int id = Integer.parseInt(txtStudentID.getText());
                currentCourse.addStudent(new Student(id, txtStudentName.getText(), txtSemester.getText()));
                txtStudentName.setText(""); txtStudentID.setText(""); txtSemester.setText("");
                updateDisplay();
            }
        });

        btnShowAll.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("--- MASTER ACADEMIC REPORT ---\n\n");
            for (Course c : allCourses) {
                sb.append(formatCourse(c)).append("\n----------------------------\n");
            }
            displayArea.setText(sb.toString());
        });

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(coursePanel, BorderLayout.NORTH);
        topContainer.add(entryPanel, BorderLayout.CENTER);
        
        add(topContainer, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(btnShowAll, BorderLayout.SOUTH);
    }

    private void updateDisplay() {
        if (currentCourse != null) {
            displayArea.setText("CURRENTLY EDITING:\n" + formatCourse(currentCourse));
        }
    }

    private String formatCourse(Course c) {
        StringBuilder sb = new StringBuilder();
        sb.append("Course #").append(c.getCourseNumber()).append(": ").append(c.getCourseCode()).append("\n");
        sb.append("Professors: ");
        for (Professor p : c.getProfs()) {
            sb.append(p.getName()).append(" (").append(p.getId()).append(") ");
        }
        sb.append("\nStudents:\n");
        for (Student s : c.getStudents()) {
            sb.append(" - ").append(s.getName()).append(" | ID: ").append(s.getId()).append(" | Sem: ").append(s.getSemester()).append("\n");
        }
        return sb.toString();
    }

    // --- SAVE AND LOAD METHODS ---
    private void saveDataToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Course c : allCourses) {
                writer.println("C:" + c.getCourseCode() + "," + c.getCourseName());
                for (Professor p : c.getProfs()) {
                    writer.println("P:" + p.getName() + "," + p.getId());
                }
                for (Student s : c.getStudents()) {
                    writer.println("S:" + s.getName() + "," + s.getId() + "," + s.getSemester());
                }
                writer.println("END_COURSE");
            }
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private void loadDataFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        try (Scanner reader = new Scanner(file)) {
            Course current = null;
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                if (line.startsWith("C:")) {
                    String[] data = line.substring(2).split(",");
                    current = new Course(data[1], data[0], "Theory");
                    allCourses.add(current);
                } else if (line.startsWith("P:") && current != null) {
                    String[] data = line.substring(2).split(",");
                    current.addProfessor(new Professor(Integer.parseInt(data[1]), data[0]));
                } else if (line.startsWith("S:") && current != null) {
                    String[] data = line.substring(2).split(",");
                    current.addStudent(new Student(Integer.parseInt(data[1]), data[0], data[2]));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CourseManagerGUI().setVisible(true));
    }
}