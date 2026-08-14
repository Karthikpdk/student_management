package student_management;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class StudentController {

    private final StudentRepository studentRepository;


    public StudentController(
            StudentRepository studentRepository) {

        this.studentRepository = studentRepository;
    }


    // =====================================================
    // SHOW ALL STUDENTS
    // =====================================================

    @GetMapping("/students")
    public String showStudents(Model model) {

        model.addAttribute(
                "students",
                studentRepository.findAll()
        );

        return "students";
    }


    // =====================================================
    // SHOW ADD STUDENT PAGE
    // =====================================================

    @GetMapping("/students/add")
    public String showAddStudentPage(Model model) {

        model.addAttribute(
                "student",
                new Student()
        );

        return "add-student";
    }


    // =====================================================
    // SAVE NEW STUDENT
    // =====================================================

    @PostMapping("/students/save")
    public String saveStudent(
            @ModelAttribute("student") Student student) {

        studentRepository.save(student);

        // After saving student, go to dashboard
        return "redirect:/dashboard";
    }


    // =====================================================
    // SHOW EDIT STUDENT PAGE
    // =====================================================

    @GetMapping("/students/edit/{id}")
    public String showEditStudentPage(
            @PathVariable Long id,
            Model model) {

        Student student =
                studentRepository
                        .findById(id)
                        .orElse(null);


        if (student == null) {

            return "redirect:/students";
        }


        model.addAttribute(
                "student",
                student
        );


        return "edit-student";
    }


    // =====================================================
    // UPDATE STUDENT
    // =====================================================

    @PostMapping("/students/update/{id}")
    public String updateStudent(
            @PathVariable Long id,
            @ModelAttribute("student") Student student) {

        Student existingStudent =
                studentRepository
                        .findById(id)
                        .orElse(null);


        if (existingStudent != null) {

            existingStudent.setName(
                    student.getName()
            );


            existingStudent.setEmail(
                    student.getEmail()
            );


            existingStudent.setPhone(
                    student.getPhone()
            );


            existingStudent.setAddress(
                    student.getAddress()
            );


            existingStudent.setCourse(
                    student.getCourse()
            );


            existingStudent.setDepartment(
                    student.getDepartment()
            );


            existingStudent.setYear(
                    student.getYear()
            );


            studentRepository.save(
                    existingStudent
            );
        }


        return "redirect:/students";
    }


    // =====================================================
    // DELETE STUDENT
    // =====================================================

    @GetMapping("/students/delete/{id}")
    public String deleteStudent(
            @PathVariable Long id) {

        if (studentRepository.existsById(id)) {

            studentRepository.deleteById(id);
        }


        return "redirect:/students";
    }
}