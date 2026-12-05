package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;

import java.util.Comparator;
import java.util.Map;

class StudentComparator implements Comparator<Student> {
    private final Map<String, Integer> courseCounts;

    StudentComparator(Map<String, Integer> courseCounts) {
        this.courseCounts = courseCounts;
    }

    @Override
    public int compare(Student s1, Student s2) {
        int result = Integer.compare(
                courseCounts.get(s2.facultyNumber()),
                courseCounts.get(s1.facultyNumber()));

        if (result != 0) {
            return result;
        }

        return s1.facultyNumber().compareTo(s2.facultyNumber());
    }
}