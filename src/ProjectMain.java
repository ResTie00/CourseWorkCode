import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class ProjectMain {
    //scanner
    public static Scanner input = new Scanner(System.in);
    // I did both HashMap and HashSet public and static to easily use it in static-methods
    public static HashMap<String, HashSet<String>> prerequisites = new HashMap<>();
    public static HashMap<String, HashSet<String>> completions = new HashMap<>();

    // First static method to print all commands
    public static String HELP(){
        return """
                ADD_COURSE <C>
                \
                ADD_PREREQ <C> <P>
                \
                PREREQS <C>
                \
                COMPLETE <student> <C>
                \
                DONE <student>
                \
                CAN_TAKE <student> <C>
                \
                EXIT
                \
                TIMING""";

    }
    //
    static void ADD_COURSE(String course){
        // If it contains already in HashSet we are returning message for idempotentness of the method
        if(prerequisites.containsKey(course)){
            System.out.println("COURSE ALREADY ADDED");
        }else {
            // Creating a new course with this name and as a value empty Hashset
            prerequisites.put(course, new HashSet<>());
            System.out.println("COURSE ADDED");
        }
    }
    //This method is not a mandatory, but if we have to not write in console that we don't expect so we can't use ADD_COURSE. Nevertheless, it does the same things
    static void ensureCourseExists(String course){
        if(!prerequisites.containsKey(course)){
            HashSet<String> set = new HashSet<>();
            prerequisites.put(course, set);
        }
    }
    //
    static void ADD_PREREQ(String course, String prereq){
        // Checking whether name of the course is equal to name of the prereq
        if(course.equals(prereq)){
            System.out.println("A COURSE CANNOT BE ITS OWN PREREQUISITE");
            return;
        }
        // Checking whether we have this course and prereq as a course in a whole HashMap
        ensureCourseExists(course);
        ensureCourseExists(prereq);
        // Adding this course as prereq for another course
        prerequisites.get(course).add(prereq);
        System.out.println("ADDED PREREQUISITE: " + prereq + " -> " + course );
    }
    //
    static void PREREQS(String course){
        // Checking if we don't have this course as a key in HashMap
        if(!prerequisites.containsKey(course)){
            System.out.println("COURSE NOT FOUND");
            return;
        }
        System.out.println("Prereqs for " + course + ": " +  prerequisites.get(course));
    }
    //
    static void COMPLETE(String student, String course){
        // Adding new student if we are getting unknown one
        completions.putIfAbsent(student, new HashSet<>());
        // Adding this course as a value to the HashMap
        completions.get(student).add(course);
        System.out.println("COMPLETED COURSE: " + course + " -> " + student);
    }
    static void DONE(String student){
        // Checking for an unknown student
        if(!completions.containsKey(student)){
            System.out.println("No record");
            return;
        }
        // Checking if student has not any completed course
        if(completions.get(student).isEmpty()){
            System.out.println(student + " has not completed any courses.");
        } else {
            // Printing all of completed courses
            System.out.println(completions.get(student));
        }

    }
    //
    static void CAN_TAKE(String student, String course){
        // Important that we are firstly checking if course contains in prereqs, and then we are checking if it is empty
        if(!prerequisites.containsKey(course) || prerequisites.get(course).isEmpty()){
            System.out.println("YES");
            return;
        }
        // Checking if completions of the student is empty and assuming it is empty
        HashSet<String> done = completions.getOrDefault(student, new HashSet<>());
        // Checking whether student can take it
        for(String prereq : prerequisites.get(course)){
            if(!done.contains(prereq)){
                System.out.println("NO");
                return;
            }
        }
        System.out.println("YES");
    }

    // Time complexity experiment
    static void TIMING(){
        prerequisites.clear();
        completions.clear();
        System.out.println("Enter quantity of the prereqs: ");
        int prereqCounts = input.nextInt();
        input.nextLine();
        System.out.println("Quantity of prereqs: " + prereqCounts);
        System.out.println("Enter quantity of the completions: ");
        int runs = input.nextInt();
        input.nextLine();
        long time = 0;
        // preparing a course to check
        ADD_COURSE("ExpCourse");
        // Adding prereqs to this course
        for (int i = 0; i < prereqCounts; i++) {
            String prereq = "PR"+i;
            ADD_PREREQ("ExpCourse", prereq);
        }
        // Counting time complexity of this experiment
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            CAN_TAKE("Student1", "ExpCourse");
            long end = System.nanoTime();
            time += end - start;
        }
        //Calculating avg
        long average =  time / runs;
        System.out.println("Total time: " + time);
        System.out.println("Average time: " + average);
    }




    public static void main(String[] args) {
        while(true){
            System.out.println("Enter Your Operation(HELP - for the list of operations): ");
            String operation = input.nextLine();
            // Separating each word from the line and adding it to array
            String[] operations = operation.split("\\s+");
            // Checking if IO is empty and cycling the loop from the start
            if(operation.trim().isEmpty())continue;
            // The first word is a command so we making it to upper case
            operation = operations[0].toUpperCase();

            if(operation.equals("HELP")){
                System.out.println(HELP());// Printing String method
            }else if(operation.equals("ADD_COURSE") ){
                // Validating IO then calling method
                if (operations.length == 2) {
                    String course = operations[1];
                    ADD_COURSE(course);
                }else System.out.println("INVALID OPERATION");
            }
            else if(operation.equals("ADD_PREREQ")){
                // Validating IO then calling method
                 if (operations.length == 3) {
                    ADD_PREREQ(operations[1], operations[2]);
                }else System.out.println("INVALID OPERATION");
            }
            else if(operation.equals("PREREQS") ) {
                // Validating IO then calling method
                if (operations.length == 2) {
                    PREREQS(operations[1]);
                }else System.out.println("INVALID OPERATION");
            }else if(operation.equals("COMPLETE") ){
                // Validating IO then calling method
                if (operations.length == 3) {
                    COMPLETE(operations[1], operations[2]);
                }else System.out.println("INVALID OPERATION");
            }else if(operation.equals("DONE") ){
                // Validating IO then calling method
                if (operations.length == 2) {
                    DONE(operations[1]);
                }else System.out.println("INVALID OPERATION");
            }else if(operation.equals("CAN_TAKE") ){
                // Validating IO then calling method
                if (operations.length == 3) {
                    CAN_TAKE(operations[1], operations[2]);
                }else System.out.println("INVALID OPERATION");
            }else if(operation.equals("EXIT") ){
                System.out.println("GOOD BYE");
                break;
            }else if(operation.equals("TIMING") ){
                TIMING();
            }
            else {
                System.out.println("INVALID OPERATION");
            }
        }
    }
}