package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatisticsDashboardImpl implements StatisticsDashboard {
    private final Map<String, CourseEnrollment> courses;
    private final Map<String, Student> students;

    StatisticsDashboardImpl(Map<String, CourseEnrollment> courses, Map<String, Student> students) {
        this.courses = courses;
        this.students = students;
    }

    @Override
    public Set<Course> getMostContestedCourses() {
        List<Course> result = new ArrayList<>();

        for (CourseEnrollment enrollment : courses.values()) {
            result.add(enrollment.course());
        }

        Collections.sort(result, new CourseComparator(courses));

        Set<Course> resultSet = new LinkedHashSet<>(result);

        return Collections.unmodifiableSet(resultSet);
    }

    @Override
    public List<Student> getBusiestStudents() {
        Map<String, Integer> courseCounts = new HashMap<>();

        for (String facultyNumber : students.keySet()) {
            courseCounts.put(facultyNumber, 0);
        }

        for (CourseEnrollment enrollment : courses.values()) {
            for (String facultyNumber : enrollment.seatedIds()) {
                courseCounts.put(facultyNumber, courseCounts.get(facultyNumber) + 1);
            }
        }

        List<Student> result = new ArrayList<>(students.values());

        Collections.sort(result, new StudentComparator(courseCounts));

        return Collections.unmodifiableList(result);
    }

    @Override
    public Map<String, Integer> countStudentsPerCourse() {
        Map<String, Integer> result = new HashMap<>();

        for (var entry : courses.entrySet()) {
            result.put(entry.getKey(), entry.getValue().seatedCount());
        }

        return Collections.unmodifiableMap(result);
    }

    @Override
    public Set<Student> getEnrolledStudents(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be null or blank.");
        }

        if (!courses.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("Course is not enlisted.");
        }

        Set<Student> result = new HashSet<>();

        for (String facultyNumber : courses.get(courseCode).seatedIds()) {
            result.add(students.get(facultyNumber));
        }

        return Collections.unmodifiableSet(result);
    }

    @Override
    public List<Student> getWaitlist(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be null or blank.");
        }

        if (!courses.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("Course is not enlisted.");
        }

        List<Student> result = new ArrayList<>();

        for (String facultyNumber : courses.get(courseCode).waitlistIds()) {
            result.add(students.get(facultyNumber));
        }

        return Collections.unmodifiableList(result);
    }
}
