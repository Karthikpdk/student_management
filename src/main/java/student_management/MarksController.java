package student_management;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/marks")
public class MarksController {

    private final MarksRepository marksRepository;

    public MarksController(MarksRepository marksRepository) {
        this.marksRepository = marksRepository;
    }

    // ==========================================
    // MARKS LIST
    // URL: http://localhost:8080/marks
    // ==========================================

    @GetMapping
    public String marks(Model model) {

        model.addAttribute("marksList", marksRepository.findAll());

        return "marks";
    }


    // ==========================================
    // ADD MARKS PAGE
    // URL: /marks/add
    // ==========================================

    @GetMapping("/add")
    public String addMarks(Model model) {

        model.addAttribute("marks", new Marks());

        return "add-marks";
    }


    // ==========================================
    // SAVE MARKS
    // URL: /marks/save
    // ==========================================

    @PostMapping("/save")
    public String saveMarks(
            @ModelAttribute("marks") Marks marks) {

        System.out.println("========== SAVING MARKS ==========");
        System.out.println("Student ID   : " + marks.getStudentId());
        System.out.println("Student Name : " + marks.getStudentName());
        System.out.println("Subject      : " + marks.getSubject());
        System.out.println("Marks        : " + marks.getMarks());

        marksRepository.save(marks);

        System.out.println("========== MARKS SAVED SUCCESSFULLY ==========");

        return "redirect:/marks";
    }


    // ==========================================
    // EDIT MARKS PAGE
    // URL: /marks/edit/1
    // ==========================================

    @GetMapping("/edit/{id}")
    public String editMarks(
            @PathVariable Long id,
            Model model) {

        Marks marks = marksRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid marks ID: " + id));

        model.addAttribute("marks", marks);

        return "edit-marks";
    }


    // ==========================================
    // UPDATE MARKS
    // URL: /marks/update/1
    // ==========================================

    @PostMapping("/update/{id}")
    public String updateMarks(
            @PathVariable Long id,
            @ModelAttribute("marks") Marks updatedMarks) {

        System.out.println("========== UPDATING MARKS ==========");

        System.out.println("ID           : " + id);
        System.out.println("Student ID   : " + updatedMarks.getStudentId());
        System.out.println("Student Name : " + updatedMarks.getStudentName());
        System.out.println("Subject      : " + updatedMarks.getSubject());
        System.out.println("Marks        : " + updatedMarks.getMarks());

        Marks existingMarks = marksRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid marks ID: " + id));

        // Keep the existing database ID
        existingMarks.setStudentId(updatedMarks.getStudentId());
        existingMarks.setStudentName(updatedMarks.getStudentName());
        existingMarks.setSubject(updatedMarks.getSubject());
        existingMarks.setMarks(updatedMarks.getMarks());

        marksRepository.save(existingMarks);

        System.out.println("========== MARKS UPDATED SUCCESSFULLY ==========");

        return "redirect:/marks";
    }


    // ==========================================
    // DELETE MARKS
    // URL: /marks/delete/1
    // ==========================================

    @GetMapping("/delete/{id}")
    public String deleteMarks(
            @PathVariable Long id) {

        marksRepository.deleteById(id);

        return "redirect:/marks";
    }
}