package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.MayTheCourseBeWithYouAPI;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseAlreadyEnrolledException;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

import java.util.HashMap;
import java.util.Map;

public class MayTheCourseBeWithYou implements MayTheCourseBeWithYouAPI {
    private final Map<String, CourseEnrollment> courses;
    private final Map<String, Student> students;

    public MayTheCourseBeWithYou() {
        courses = new HashMap<>();
        students = new HashMap<>();
    }

    @Override
    public void enlistCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }

        if (courses.containsKey(course.code())) {
            throw new CourseAlreadyEnrolledException("Course is already enrolled.");
        }

        courses.put(course.code(), new CourseEnrollment(course));
    }

    @Override
    public Course delistCourse(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be null or blank.");
        }

        if (!courses.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("Course is not enlisted.");
        }

        return courses.remove(courseCode).course();
    }

    @Override
    public boolean enroll(Student student, String courseCode) {
        if (student == null || courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Student cannot be null and course code cannot be null or blank.");
        }

        if (!courses.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("Course is not enlisted.");
        }

        if (!students.containsKey(student.facultyNumber())) {
            students.put(student.facultyNumber(), student);
        }

        return courses.get(courseCode).enroll(student.facultyNumber());
    }

    @Override
    public boolean drop(Student student, String courseCode) {
        if (student == null || courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Student cannot be null and course code cannot be null or blank.");
        }

        if (!courses.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("Course is not enlisted.");
        }

        return courses.get(courseCode).drop(student.facultyNumber());
    }

    @Override
    public StatisticsDashboard getStatisticsDashboard() {
        return new StatisticsDashboardImpl(courses, students);
    }
}
