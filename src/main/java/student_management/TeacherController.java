package student_management;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/teachers")
public class TeacherController {

    private final TeacherRepository teacherRepository;

    public TeacherController(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    // =========================
    // SHOW ALL TEACHERS
    // URL: /teachers
    // =========================
    @GetMapping
    public String teachers(Model model) {

        model.addAttribute(
                "teachers",
                teacherRepository.findAll()
        );

        return "teachers";
    }


    // =========================
    // SHOW ADD TEACHER FORM
    // URL: /teachers/add
    // =========================
    @GetMapping("/add")
    public String addTeacher(Model model) {

        model.addAttribute(
                "teacher",
                new Teacher()
        );

        return "add-teacher";
    }


    // =========================
    // SAVE NEW TEACHER
    // POST: /teachers/save
    // =========================
    @PostMapping("/save")
    public String saveTeacher(
            @ModelAttribute("teacher") Teacher teacher) {

        teacherRepository.save(teacher);

        // After saving teacher, go to dashboard
        return "redirect:/dashboard";
    }


    // =========================
    // SHOW EDIT FORM
    // URL: /teachers/edit/{id}
    // =========================
    @GetMapping("/edit/{id}")
    public String editTeacher(
            @PathVariable Long id,
            Model model) {

        Teacher teacher = teacherRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Teacher not found with id: " + id
                        )
                );

        model.addAttribute(
                "teacher",
                teacher
        );

        return "edit-teacher";
    }


    // =========================
    // UPDATE TEACHER
    // POST: /teachers/update
    // =========================
    @PostMapping("/update")
    public String updateTeacher(
            @ModelAttribute("teacher") Teacher teacher) {

        teacherRepository.save(teacher);

        return "redirect:/teachers";
    }


    // =========================
    // DELETE TEACHER
    // URL: /teachers/delete/{id}
    // =========================
    @GetMapping("/delete/{id}")
    public String deleteTeacher(
            @PathVariable Long id) {

        teacherRepository.deleteById(id);

        return "redirect:/teachers";
    }
}