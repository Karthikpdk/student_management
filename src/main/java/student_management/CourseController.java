package student_management;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    // =====================================================
    // COURSE LIST
    // /courses
    // =====================================================

    @GetMapping
    public String courses(
            @RequestParam(required = false) String search,
            Model model) {

        if (search != null && !search.trim().isEmpty()) {

            String keyword = search.toLowerCase().trim();

            model.addAttribute(
                    "courses",
                    courseRepository.findAll()
                            .stream()
                            .filter(course ->
                                    course.getCourseName()
                                            .toLowerCase()
                                            .contains(keyword)
                                            ||
                                            course.getCourseCode()
                                                    .toLowerCase()
                                                    .contains(keyword)
                            )
                            .toList()
            );

            model.addAttribute("search", search);

        } else {

            model.addAttribute(
                    "courses",
                    courseRepository.findAll()
            );

            model.addAttribute("search", "");
        }

        return "courses";
    }


    // =====================================================
    // ADD COURSE PAGE
    // /courses/add
    // =====================================================

    @GetMapping("/add")
    public String showAddCourse(Model model) {

        // VERY IMPORTANT
        // add-course.html uses ${course}
        model.addAttribute("course", new Course());

        return "add-course";
    }


    // =====================================================
    // SAVE COURSE
    // /courses/save
    // =====================================================

    @PostMapping("/save")
    public String saveCourse(
            @ModelAttribute("course") Course course) {

        courseRepository.save(course);

        return "redirect:/courses?success=added";
    }


    // =====================================================
    // EDIT COURSE
    // /courses/edit/{id}
    // =====================================================

    @GetMapping("/edit/{id}")
    public String showEditCourse(
            @PathVariable Long id,
            Model model) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Course not found: " + id
                        ));

        model.addAttribute("course", course);

        return "edit-course";
    }


    // =====================================================
    // UPDATE COURSE
    // /courses/update/{id}
    // =====================================================

    @PostMapping("/update/{id}")
    public String updateCourse(
            @PathVariable Long id,
            @ModelAttribute("course") Course course) {

        Course existingCourse =
                courseRepository.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Course not found: " + id
                                ));

        existingCourse.setCourseCode(
                course.getCourseCode()
        );

        existingCourse.setCourseName(
                course.getCourseName()
        );

        existingCourse.setDuration(
                course.getDuration()
        );

        courseRepository.save(existingCourse);

        return "redirect:/courses?success=updated";
    }


    // =====================================================
    // DELETE COURSE
    // /courses/delete/{id}
    // =====================================================

    @PostMapping("/delete/{id}")
    public String deleteCourse(
            @PathVariable Long id) {

        if (courseRepository.existsById(id)) {

            courseRepository.deleteById(id);

            return "redirect:/courses?success=deleted";
        }

        return "redirect:/courses?error=notfound";
    }
}