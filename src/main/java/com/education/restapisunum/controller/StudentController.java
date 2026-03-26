package com.education.restapisunum.controller;

import com.education.restapisunum.entity.Student;
import com.education.restapisunum.repository.StudentRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students") // Versiyonlama (v1) prensibine uygun [cite: 56, 57]
@CrossOrigin(origins = "*") // Vue.js frontend'imizin erişebilmesi için
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // 1. GET - Tüm öğrencileri getir (Kaynak listeleme) [cite: 31]
    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // 2. POST - Yeni öğrenci oluştur (JSON Veri Yapısı kullanılır) [cite: 31, 51]
    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return repository.save(student);
    }

    // 3. DELETE - ID'ye göre sil (URI üzerinden kimlik belirleme) [cite: 27, 31]
    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        repository.deleteById(id);
    }

    // 4. PUT - Güncelleme işlemi [cite: 31]
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student updatedStudent) {
        return repository.findById(id)
                .map(student -> {
                    student.setName(updatedStudent.getName());
                    student.setEmail(updatedStudent.getEmail());
                    return repository.save(student);
                })
                .orElseGet(() -> {
                    updatedStudent.setId(id);
                    return repository.save(updatedStudent);
                });
    }
}