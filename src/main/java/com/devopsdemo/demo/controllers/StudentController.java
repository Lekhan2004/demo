package com.devopsdemo.demo.controllers;

import com.devopsdemo.demo.dao.StudentRepository;
import com.devopsdemo.demo.models.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("students")
public class StudentController {

    private final StudentRepository studentRepository;

    @Autowired
    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // 1. GET ALL STUDENTS (READ)
    // URL: GET /students/
    @GetMapping("getAll")
    public List<Student> getStudents() {
        List <Student> students = studentRepository.findAll();
        return students;
    }

    // 2. POST A STUDENT (CREATE)
    // URL: POST /students
    // Request Body: {"fullName": "Jane Doe", "email": "jane@example.com"}
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Returns HTTP 201 on success
    public Student createStudent(@RequestBody Student student) {
        // The save() method inserts a new document if the ID is null
        return studentRepository.save(student);
    }

    // 3. UPDATE A STUDENT (UPDATE)
    // URL: PUT /students/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable String id, @RequestBody Student studentDetails) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isPresent()) {
            Student existingStudent = studentOptional.get();

            // Apply updates from the request body
            existingStudent.setFullName(studentDetails.getFullName());
            existingStudent.setEmail(studentDetails.getEmail());

            // The save() method performs an update since the ID is present
            Student updatedStudent = studentRepository.save(existingStudent);
            return ResponseEntity.ok(updatedStudent); // Returns HTTP 200 OK
        } else {
            return ResponseEntity.notFound().build(); // Returns HTTP 404 Not Found
        }
    }

    // 4. DELETE A STUDENT (DELETE)
    // URL: DELETE /students/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable String id) {
        // Check existence for cleaner error handling
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            // Returns HTTP 204 No Content on successful deletion
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build(); // Returns HTTP 404 Not Found
        }
    }
}