// Child class demonstrates INHERITANCE.
public class Student extends User {
    public Student(String name, String studentId) {
        super(name, studentId);
    }

    // Method overriding demonstrates RUNTIME POLYMORPHISM.
    @Override
    public String getRole() {
        return "Student";
    }
}
