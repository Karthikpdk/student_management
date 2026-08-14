package student_management;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceRepository attendanceRepository;

    public AttendanceController(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }


    // =========================================================
    // ATTENDANCE LIST
    // URL: /attendance
    // =========================================================

    @GetMapping
    public String attendance(Model model) {

        model.addAttribute(
                "attendances",
                attendanceRepository.findAll()
        );

        return "attendance";
    }


    // =========================================================
    // ADD ATTENDANCE PAGE
    // URL: /attendance/add
    // =========================================================

    @GetMapping("/add")
    public String addAttendancePage(Model model) {

        Attendance attendance = new Attendance();

        attendance.setDate(LocalDate.now());

        model.addAttribute("attendance", attendance);

        return "add-attendance";
    }


    // =========================================================
    // SAVE ATTENDANCE
    // URL: POST /attendance/add
    // =========================================================

    @PostMapping("/add")
    public String saveAttendance(
            @ModelAttribute("attendance") Attendance attendance,
            Model model) {

        try {

            if (attendance.getStudentId() == null) {
                model.addAttribute(
                        "error",
                        "Student roll number is required."
                );

                return "add-attendance";
            }

            if (attendance.getStudentName() == null ||
                    attendance.getStudentName().trim().isEmpty()) {

                model.addAttribute(
                        "error",
                        "Student name is required."
                );

                return "add-attendance";
            }

            if (attendance.getCourseCode() == null ||
                    attendance.getCourseCode().trim().isEmpty()) {

                model.addAttribute(
                        "error",
                        "Please select a course."
                );

                return "add-attendance";
            }

            if (attendance.getCourseName() == null ||
                    attendance.getCourseName().trim().isEmpty()) {

                model.addAttribute(
                        "error",
                        "Please select a course."
                );

                return "add-attendance";
            }

            if (attendance.getDate() == null) {
                attendance.setDate(LocalDate.now());
            }

            if (attendance.getStatus() == null ||
                    attendance.getStatus().trim().isEmpty()) {

                model.addAttribute(
                        "error",
                        "Please select attendance status."
                );

                return "add-attendance";
            }

            attendanceRepository.save(attendance);

            return "redirect:/attendance?success=Attendance+saved+successfully";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Unable to save attendance: " + e.getMessage()
            );

            return "add-attendance";
        }
    }


    // =========================================================
    // EDIT ATTENDANCE PAGE
    // URL: /attendance/edit/{id}
    // =========================================================

    @GetMapping("/edit/{id}")
    public String editAttendancePage(
            @PathVariable Long id,
            Model model) {

        Attendance attendance =
                attendanceRepository.findById(id).orElse(null);

        if (attendance == null) {

            return "redirect:/attendance?error=Attendance+record+not+found";
        }

        model.addAttribute(
                "attendance",
                attendance
        );

        return "edit-attendance";
    }


    // =========================================================
    // UPDATE ATTENDANCE
    // URL: POST /attendance/update/{id}
    // =========================================================

    @PostMapping("/update/{id}")
    public String updateAttendance(
            @PathVariable Long id,
            @ModelAttribute("attendance") Attendance formAttendance,
            Model model) {

        Attendance existingAttendance =
                attendanceRepository.findById(id).orElse(null);

        if (existingAttendance == null) {

            return "redirect:/attendance?error=Attendance+record+not+found";
        }


        if (formAttendance.getStudentId() == null) {

            model.addAttribute(
                    "error",
                    "Student roll number is required."
            );

            formAttendance.setId(id);

            return "edit-attendance";
        }


        if (formAttendance.getStudentName() == null ||
                formAttendance.getStudentName().trim().isEmpty()) {

            model.addAttribute(
                    "error",
                    "Student name is required."
            );

            formAttendance.setId(id);

            return "edit-attendance";
        }


        if (formAttendance.getCourseCode() == null ||
                formAttendance.getCourseCode().trim().isEmpty()) {

            model.addAttribute(
                    "error",
                    "Please select a course."
            );

            formAttendance.setId(id);

            return "edit-attendance";
        }


        if (formAttendance.getCourseName() == null ||
                formAttendance.getCourseName().trim().isEmpty()) {

            model.addAttribute(
                    "error",
                    "Please select a course."
            );

            formAttendance.setId(id);

            return "edit-attendance";
        }


        if (formAttendance.getDate() == null) {

            model.addAttribute(
                    "error",
                    "Please select attendance date."
            );

            formAttendance.setId(id);

            return "edit-attendance";
        }


        if (formAttendance.getStatus() == null ||
                formAttendance.getStatus().trim().isEmpty()) {

            model.addAttribute(
                    "error",
                    "Please select attendance status."
            );

            formAttendance.setId(id);

            return "edit-attendance";
        }


        existingAttendance.setStudentId(
                formAttendance.getStudentId()
        );

        existingAttendance.setStudentName(
                formAttendance.getStudentName().trim()
        );

        existingAttendance.setCourseCode(
                formAttendance.getCourseCode()
        );

        existingAttendance.setCourseName(
                formAttendance.getCourseName()
        );

        existingAttendance.setDate(
                formAttendance.getDate()
        );

        existingAttendance.setStatus(
                formAttendance.getStatus()
        );


        attendanceRepository.save(existingAttendance);


        return "redirect:/attendance?success=Attendance+updated+successfully";
    }


    // =========================================================
    // DELETE ATTENDANCE
    // URL: GET /attendance/delete/{id}
    // =========================================================

    @GetMapping("/delete/{id}")
    public String deleteAttendance(
            @PathVariable Long id) {

        if (attendanceRepository.existsById(id)) {

            attendanceRepository.deleteById(id);

            return "redirect:/attendance?success=Attendance+deleted+successfully";
        }

        return "redirect:/attendance?error=Attendance+record+not+found";
    }


    // =========================================================
    // SUCCESS / ERROR MESSAGE
    // =========================================================

    @ModelAttribute
    public void addMessages(
            @RequestParam(value = "success", required = false)
            String success,

            @RequestParam(value = "error", required = false)
            String error,

            Model model) {

        if (success != null && !success.isBlank()) {
            model.addAttribute("success", success);
        }

        if (error != null && !error.isBlank()) {
            model.addAttribute("error", error);
        }
    }
}