package com.nextgen.voting.repository;

import com.nextgen.voting.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByZprn(String zprn);
    Optional<Student> findByEmailIgnoreCase(String email);
    boolean existsByZprn(String zprn);
    boolean existsByEmailIgnoreCase(String email);
    List<Student> findByClassNameIgnoreCaseAndDivisionIgnoreCase(String className, String division);
    List<Student> findAllByOrderByClassNameAscDivisionAscNameAsc();
    long countByVerifiedTrue();
}
