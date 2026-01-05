public class Student extends Person {
    private String semester;

    public Student(int id, String name, String semester) {
        super(id, name);
        this.semester = semester;
    }

    public String getSemester() {
        return semester;
    }
}