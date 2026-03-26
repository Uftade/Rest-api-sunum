package com.education.restapisunum.repository;


import com.education.restapisunum.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    // JpaRepository sayesinde save, findById, findAll, deleteById gibi
    // tüm CRUD işlemleri hazır gelir. Bu da sunumundaki "Standart" prensibine örnektir[cite: 14].
}
