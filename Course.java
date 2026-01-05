 import java.util.ArrayList;

public class Course {
    private static int totalCourseCount = 0;
    private int courseNumber;
    private String courseName;
    private String courseCode;
    private int credits;
    private ArrayList<Professor> assignedProfs = new ArrayList<>();
    private ArrayList<Student> studentList = new ArrayList<>();

    public Course(String name, String code, String type) {
        totalCourseCount++;
        this.courseNumber = totalCourseCount;
        this.courseName = name;
        this.courseCode = code;
        this.credits = type.equalsIgnoreCase("Theory") ? 3 : 1;
    }

    // Getters for GUI and Saving logic
    public String getCourseName() { return courseName; }
    public String getCourseCode() { return courseCode; }
    public int getCourseNumber() { return courseNumber; }
    public int getCredits() { return credits; }
    public ArrayList<Professor> getProfs() { return assignedProfs; }
    public ArrayList<Student> getStudents() { return studentList; }

    public void addProfessor(Professor p) { assignedProfs.add(p); }
    public void addStudent(Student s) { studentList.add(s); }
}