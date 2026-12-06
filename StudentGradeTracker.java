import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

public class StudentGradeTracker {

    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();
    private static final String FILE_NAME = "students.csv";

    // Student class
    static class Student {
        int id;
        String name;
        double marks;

        Student(int id, String name, double marks) {
            this.id = id;
            this.name = name;
            this.marks = marks;
        }

        String getGrade() {
            if (marks >= 90) return "A+";
            if (marks >= 80) return "A";
            if (marks >= 70) return "B";
            if (marks >= 60) return "C";
            if (marks >= 50) return "D";
            return "F";
        }

        String getStatus() {
            return marks >= 35 ? "Pass" : "Fail";
        }
    }

    // Main method
    public static void main(String[] args) {
        loadStudents();

        System.out.println("==================================");
        System.out.println("     STUDENT GRADE TRACKER");
        System.out.println("==================================");

        while (true) {
            showMenu();

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    searchStudent();
                    break;

                case 4:
                    updateStudent();
                    break;

                case 5:
                    deleteStudent();
                    break;

                case 6:
                    showReport();
                    break;

                case 0:
                    saveStudents();
                    System.out.println("Thank you for using the system!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Display menu
    private static void showMenu() {
        System.out.println("\n---------- MAIN MENU ----------");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. View Summary Report");
        System.out.println("0. Exit");
        System.out.println("--------------------------------");
    }

    // Add a student
    private static void addStudent() {
        System.out.println("\n--- Add Student ---");

        int id = readInt("Enter student ID: ");

        if (findStudent(id) != null) {
            System.out.println("Student ID already exists.");
            return;
        }

        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        // Commas are not allowed because we use CSV storage
        if (name.contains(",")) {
            System.out.println("Please do not use commas in the name.");
            return;
        }

        double marks = readMarks();

        students.add(new Student(id, name, marks));
        saveStudents();

        System.out.println("Student added successfully!");
    }

    // View all students
    private static void viewStudents() {
        System.out.println("\n--- All Students ---");

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        printTableHeader();

        for (Student s : students) {
            printStudent(s);
        }
    }

    // Search a student by ID
    private static void searchStudent() {
        System.out.println("\n--- Search Student ---");

        int id = readInt("Enter student ID: ");
        Student s = findStudent(id);

        if (s == null) {
            System.out.println("Student not found.");
        } else {
            printTableHeader();
            printStudent(s);
        }
    }

    // Update student details
    private static void updateStudent() {
        System.out.println("\n--- Update Student ---");

        int id = readInt("Enter student ID: ");
        Student s = findStudent(id);

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Current name: " + s.name);
        System.out.print("Enter new name (press Enter to keep): ");
        String name = sc.nextLine().trim();

        if (!name.isEmpty()) {
            if (name.contains(",")) {
                System.out.println("Commas are not allowed in names.");
                return;
            }
            s.name = name;
        }

        System.out.println("Current marks: " + s.marks);
        System.out.print("Update marks? (y/n): ");
        String answer = sc.nextLine().trim();

        if (answer.equalsIgnoreCase("y")) {
            s.marks = readMarks();
        }

        saveStudents();
        System.out.println("Student updated successfully!");
    }

    // Delete a student
    private static void deleteStudent() {
        System.out.println("\n--- Delete Student ---");

        int id = readInt("Enter student ID: ");
        Student s = findStudent(id);

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.print("Delete " + s.name + "? (y/n): ");
        String answer = sc.nextLine().trim();

        if (answer.equalsIgnoreCase("y")) {
            students.remove(s);
            saveStudents();
            System.out.println("Student deleted successfully!");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // Summary report
    private static void showReport() {
        System.out.println("\n--- Summary Report ---");

        if (students.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        double total = 0;
        double highest = students.get(0).marks;
        double lowest = students.get(0).marks;

        Student topStudent = students.get(0);
        Student lowStudent = students.get(0);

        int passCount = 0;
        int failCount = 0;

        for (Student s : students) {
            total += s.marks;

            if (s.marks > highest) {
                highest = s.marks;
                topStudent = s;
            }

            if (s.marks < lowest) {
                lowest = s.marks;
                lowStudent = s;
            }

            if (s.marks >= 35) {
                passCount++;
            } else {
                failCount++;
            }
        }

        double average = total / students.size();

        System.out.printf("Total Students : %d%n", students.size());
        System.out.printf("Average Marks  : %.2f%n", average);
        System.out.printf("Highest Marks  : %.2f (%s)%n",
                highest, topStudent.name);
        System.out.printf("Lowest Marks   : %.2f (%s)%n",
                lowest, lowStudent.name);
        System.out.println("Passed Students: " + passCount);
        System.out.println("Failed Students: " + failCount);

        System.out.println("\n--- Grade Distribution ---");
        int aPlus = 0, a = 0, b = 0, c = 0, d = 0, f = 0;

        for (Student s : students) {
            switch (s.getGrade()) {
                case "A+": aPlus++; break;
                case "A": a++; break;
                case "B": b++; break;
                case "C": c++; break;
                case "D": d++; break;
                case "F": f++; break;
            }
        }

        System.out.println("A+ : " + aPlus);
        System.out.println("A  : " + a);
        System.out.println("B  : " + b);
        System.out.println("C  : " + c);
        System.out.println("D  : " + d);
        System.out.println("F  : " + f);
    }

    // Find student by ID
    private static Student findStudent(int id) {
        for (Student s : students) {
            if (s.id == id) {
                return s;
            }
        }
        return null;
    }

    // Print table header
    private static void printTableHeader() {
        System.out.printf("%-8s %-20s %-10s %-8s %-8s%n",
                "ID", "Name", "Marks", "Grade", "Status");
        System.out.println("------------------------------------------------------------");
    }

    // Print one student
    private static void printStudent(Student s) {
        System.out.printf("%-8d %-20s %-10.2f %-8s %-8s%n",
                s.id, s.name, s.marks, s.getGrade(), s.getStatus());
    }

    // Read valid marks between 0 and 100
    private static double readMarks() {
        while (true) {
            System.out.print("Enter marks (0-100): ");
            String input = sc.nextLine().trim();

            try {
                double marks = Double.parseDouble(input);

                if (marks >= 0 && marks <= 100) {
                    return marks;
                }

                System.out.println("Marks must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Read valid integer
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    // Save students to file
    private static void saveStudents() {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(FILE_NAME))) {

            for (Student s : students) {
                writer.println(s.id + "," + s.name + "," + s.marks);
            }

        } catch (IOException e) {
            System.out.println("Error saving student data: " + e.getMessage());
        }
    }

    // Load students from file
    private static void loadStudents() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length == 3) {
                    try {
                        int id = Integer.parseInt(data[0]);
                        String name = data[1];
                        double marks = Double.parseDouble(data[2]);

                        if (marks >= 0 && marks <= 100
                                && findStudent(id) == null) {
                            students.add(new Student(id, name, marks));
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping invalid record.");
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading student data: " + e.getMessage());
        }
    }
}