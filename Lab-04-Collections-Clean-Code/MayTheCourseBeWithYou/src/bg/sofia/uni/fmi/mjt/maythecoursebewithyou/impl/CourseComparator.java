package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;

import java.util.Comparator;
import java.util.Map;

class CourseComparator implements Comparator<Course> {
    private final Map<String, CourseEnrollment> courses;

    CourseComparator(Map<String, CourseEnrollment> courses) {
        this.courses = courses;
    }

    @Override
    public int compare(Course c1, Course c2) {
        CourseEnrollment e1 = courses.get(c1.code());
        CourseEnrollment e2 = courses.get(c2.code());

        int result = Integer.compare(e2.waitlistCount(), e1.waitlistCount());

        if (result != 0) {
            return result;
        }

        result = Integer.compare(e2.seatedCount(), e1.seatedCount());

        if (result != 0) {
            return result;
        }

        return c1.title().compareTo(c2.title());
    }
}