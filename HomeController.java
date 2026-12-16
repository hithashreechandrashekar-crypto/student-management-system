
package com.example.student_management_system;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    private final StudentRepository studentRepository;

    public HomeController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/")
    public String home(Model model) {

        List<Student> students = studentRepository.findAll();

        long totalDepartments = students.stream()
                .map(student -> student.getDepartment())
                .filter(department -> department != null && !department.isBlank())
                .map(department -> department.trim())
                .distinct()
                .count();

        LocalDate today = LocalDate.now();

        long newAdmissions = students.stream()
                .filter(student -> student.getAdmissionDate() != null)
                .filter(student -> {
                    LocalDate date = student.getAdmissionDate();
                    return date.getMonth() == today.getMonth()
                            && date.getYear() == today.getYear();
                })
                .count();

        model.addAttribute("students", students);
        model.addAttribute("totalStudents", students.size());
        model.addAttribute("totalDepartments", totalDepartments);
        model.addAttribute("newAdmissions", newAdmissions);

        return "index";
    }

    @GetMapping("/students/add")
    public String addStudent() {
        return "add-student";
    }

    @PostMapping("/students/add")
    public String saveStudent(
            @RequestParam String name,
            @RequestParam String usn,
            @RequestParam String email,
            @RequestParam String department,
            RedirectAttributes redirectAttributes) {

        Student student = new Student(name, usn, email, department);
        studentRepository.save(student);

        redirectAttributes.addFlashAttribute(
                "message", "Student added successfully!");

        return "redirect:/students/add";
    }

    // Open the separate Edit Student page
    @GetMapping("/students/edit")
    public String editStudent(@RequestParam Long id, Model model) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID"));

        model.addAttribute("student", student);

        return "edit-student";
    }

    // Save updated student details
    @PostMapping("/students/update")
    public String updateStudent(
            @RequestParam Long id,
            @RequestParam String name,
            @RequestParam String usn,
            @RequestParam String email,
            @RequestParam String department,
            RedirectAttributes redirectAttributes) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID"));

        student.setName(name);
        student.setUsn(usn);
        student.setEmail(email);
        student.setDepartment(department);

        studentRepository.save(student);

        redirectAttributes.addFlashAttribute(
                "message", "Student updated successfully!");

        return "redirect:/";
    }

    @PostMapping("/students/delete")
    public String deleteStudent(
            @RequestParam Long id,
            RedirectAttributes redirectAttributes) {

        studentRepository.deleteById(id);

        redirectAttributes.addFlashAttribute(
                "message", "Student deleted successfully!");

        return "redirect:/";
    }
}
