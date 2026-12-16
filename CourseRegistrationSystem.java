import java.util.*;
import java.util.concurrent.*;

public class CourseRegistrationSystem {

    static final String[] COURSES = {"STIWK3014", "STIA1113", "STIA2024", "STID3014", "STIV3054"};

    static String studentId(int i) {
        return "S" + (280000 + i);
    }

    // Uneven distribution so that STIWK3014 is the most popular course
    static String courseFor(int i) {
        return i % 4 == 0 ? COURSES[0] : COURSES[i % COURSES.length];
    }

    public static void main(String[] args) {
        taskList();
        taskSet();
        Map<String, String> registrations = taskMap();
        taskQueue();
        taskParallel(registrations);
    }

    static void taskList() {
        System.out.println("\n===== TASK 1: CopyOnWriteArrayList =====");
        List<String> records = new CopyOnWriteArrayList<>();
        for (int i = 1; i <= 50; i++) {
            records.add(studentId(i) + " - " + courseFor(i));
        }
        records.forEach(System.out::println);
        System.out.println("Total registration requests: " + records.size());

        // contains() on the full record matches the exact string only,
        // so course codes are collected to check whether a course exists
        List<String> courseList = new CopyOnWriteArrayList<>();
        for (String r : records) {
            courseList.add(r.split(" - ")[1]);
        }
        System.out.println("STIWK3014 exists: " + courseList.contains("STIWK3014"));
        System.out.println("Record at index 10: " + records.get(10));
    }

    static void taskSet() {
        System.out.println("\n===== TASK 2: Concurrent Set =====");
        Set<String> codes = ConcurrentHashMap.newKeySet();
        for (String c : COURSES) {
            codes.add(c);
        }
        System.out.println("Add duplicate STIWK3014: " + codes.add("STIWK3014"));
        System.out.println("Add duplicate STIA1113: " + codes.add("STIA1113"));
        System.out.println("Unique course codes: " + codes);
        System.out.println("STID3014 exists: " + codes.contains("STID3014"));
        codes.remove("STID3014");
        System.out.println("After removing STID3014: " + codes);
        System.out.println("Number of course codes: " + codes.size());
    }

    static Map<String, String> taskMap() {
        System.out.println("\n===== TASK 3: ConcurrentHashMap =====");
        ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
        for (int i = 1; i <= 50; i++) {
            map.put(studentId(i), courseFor(i));
        }
        System.out.println("Course of S280005: " + map.get("S280005"));
        map.replace("S280005", "STIV3054");
        System.out.println("Updated course of S280005: " + map.get("S280005"));
        System.out.println("S280010 exists: " + map.containsKey("S280010"));
        map.remove("S280010");
        System.out.println("S280010 exists after removal: " + map.containsKey("S280010"));
        System.out.println("All registrations:");
        new TreeMap<>(map).forEach((id, course) -> System.out.println(id + " -> " + course));
        System.out.println("Total registrations: " + map.size());
        return map;
    }

    static void taskQueue() {
        System.out.println("\n===== TASK 4: ConcurrentLinkedQueue =====");
        Queue<String> queue = new ConcurrentLinkedQueue<>();
        for (int i = 1; i <= 5; i++) {
            queue.offer("Request " + i + ": " + studentId(i) + " add " + courseFor(i));
        }
        System.out.println("First request waiting: " + queue.peek());
        while (!queue.isEmpty()) {
            System.out.println("Processed " + queue.poll());
        }
        System.out.println("Queue empty: " + queue.isEmpty());
    }

    static void taskParallel(Map<String, String> map) {
        System.out.println("\n===== TASK 5: Parallel Stream =====");
        Set<String> threads = ConcurrentHashMap.newKeySet();
        Map<String, Long> counts = new ConcurrentHashMap<>();

        for (String course : COURSES) {
            long total = map.values().parallelStream()
                    .filter(c -> {
                        threads.add(Thread.currentThread().getName());
                        return c.equals(course);
                    })
                    .count();
            counts.put(course, total);
        }
        counts.forEach((course, total) -> System.out.println(course + ": " + total + " students"));

        String popular = Collections.max(counts.entrySet(), Map.Entry.comparingByValue()).getKey();
        System.out.println("Most popular course: " + popular + " (" + counts.get(popular) + " students)");

        System.out.println("Sample processing by thread:");
        map.entrySet().parallelStream()
                .filter(e -> e.getValue().equals(popular))
                .forEach(e -> System.out.println(Thread.currentThread().getName() + " processed " + e.getKey()));
        System.out.println("Threads used for counting: " + threads);
    }
}
