// Parent class: common details shared by all users.
public class User {
    protected String name;
    protected String studentId;

    public User(String name, String studentId) {
        this.name = name;
        this.studentId = studentId;
    }

    public String getName() { return name; }
    public String getStudentId() { return studentId; }

    public String getRole() {
        return "User";
    }
}
