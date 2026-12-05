package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.AlreadyEnrolledException;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

class CourseEnrollment {
    private final Course course;
    private final Set<String> students;
    private final Queue<String> waitlist;

    CourseEnrollment(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        this.course = course;
        this.students = new HashSet<>();
        this.waitlist = new ArrayDeque<>();
    }

    public boolean enroll(String facultyNumber) {
        if (students.contains(facultyNumber) || waitlist.contains(facultyNumber)) {
            throw new AlreadyEnrolledException("Student is already enrolled or waitlisted.");
        }

        if (students.size() < course.capacity()) {
            students.add(facultyNumber);
            return true;
        }

        waitlist.add(facultyNumber);
        return false;
    }

    public boolean drop(String facultyNumber) {
        if (students.contains(facultyNumber)) {
            students.remove(facultyNumber);

            if (!waitlist.isEmpty()) {
                students.add(waitlist.remove());
            }

            return true;
        }
        if (waitlist.contains(facultyNumber)) {
            waitlist.remove(facultyNumber);
            return true;
        }

        return false;
    }

    public Course course() {
        return course;
    }

    public int seatedCount() {
        return students.size();
    }

    public int waitlistCount() {
        return waitlist.size();
    }

    public Set<String> seatedIds() {
        return Set.copyOf(students);
    }

    public List<String> waitlistIds() {
        return List.copyOf(waitlist);
    }
}