package student_management;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    // =====================================================
    // REPOSITORIES
    // =====================================================

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final MarksRepository marksRepository;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public AuthController(
            UserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            MarksRepository marksRepository) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.marksRepository = marksRepository;
    }

    // =====================================================
    // HOME
    // URL: /
    // =====================================================

    @GetMapping("/")
    public String home() {

        return "redirect:/login";
    }

    // =====================================================
    // REGISTER PAGE
    // URL: /register
    // =====================================================

    @GetMapping("/register")
    public String registerPage(Model model) {

        model.addAttribute(
                "defaultUsername",
                "admin"
        );

        return "register";
    }

    // =====================================================
    // REGISTER
    // URL: /register
    // =====================================================

    @PostMapping("/register")
    public String register(
            @RequestParam("name") String name,
            @RequestParam("password") String password,
            Model model) {

        // -------------------------------------------------
        // CLEAN INPUT
        // -------------------------------------------------

        name = name.trim();
        password = password.trim();

        // -------------------------------------------------
        // VALIDATE NAME
        // -------------------------------------------------

        if (name.isEmpty()) {

            model.addAttribute(
                    "error",
                    "Full name is required."
            );

            model.addAttribute(
                    "defaultUsername",
                    "admin"
            );

            return "register";
        }

        // -------------------------------------------------
        // VALIDATE PASSWORD
        // -------------------------------------------------

        if (password.isEmpty()) {

            model.addAttribute(
                    "error",
                    "Password is required."
            );

            model.addAttribute(
                    "defaultUsername",
                    "admin"
            );

            return "register";
        }

        // -------------------------------------------------
        // FIXED USERNAME
        // -------------------------------------------------

        String username = "admin";

        // -------------------------------------------------
        // CHECK EXISTING ADMIN
        // -------------------------------------------------

        User existingUser =
                userRepository
                        .findByEmail(username)
                        .orElse(null);

        User user;

        // -------------------------------------------------
        // CREATE OR UPDATE ADMIN
        // -------------------------------------------------

        if (existingUser != null) {

            user = existingUser;

            user.setName(name);
            user.setPassword(password);
            user.setRole("ADMIN");

        } else {

            user = new User(
                    name,
                    username,
                    password,
                    "ADMIN"
            );
        }

        // -------------------------------------------------
        // SAVE USER
        // -------------------------------------------------

        userRepository.save(user);

        // -------------------------------------------------
        // SUCCESS MESSAGE
        // -------------------------------------------------

        model.addAttribute(
                "message",
                "Registration successful. Please login."
        );

        model.addAttribute(
                "registeredUsername",
                "admin"
        );

        model.addAttribute(
                "defaultUsername",
                "admin"
        );

        return "login";
    }

    // =====================================================
    // LOGIN PAGE
    // URL: /login
    // =====================================================

    @GetMapping("/login")
    public String loginPage(Model model) {

        model.addAttribute(
                "defaultUsername",
                "admin"
        );

        return "login";
    }

    // =====================================================
    // LOGIN
    // URL: /login
    // =====================================================

    @PostMapping("/login")
    public String login(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        // -------------------------------------------------
        // USERNAME IS ALWAYS ADMIN
        // -------------------------------------------------

        username = "admin";

        // -------------------------------------------------
        // FIND ADMIN
        // -------------------------------------------------

        User user =
                userRepository
                        .findByEmail(username)
                        .orElse(null);

        // -------------------------------------------------
        // USER NOT FOUND
        // -------------------------------------------------

        if (user == null) {

            model.addAttribute(
                    "error",
                    "Admin account not found. Please register first."
            );

            model.addAttribute(
                    "defaultUsername",
                    "admin"
            );

            return "login";
        }

        // -------------------------------------------------
        // CHECK PASSWORD
        // -------------------------------------------------

        if (user.getPassword().equals(password)) {

            session.setAttribute(
                    "loggedInUser",
                    user
            );

            return "redirect:/dashboard";
        }

        // -------------------------------------------------
        // LOGIN FAILED
        // -------------------------------------------------

        model.addAttribute(
                "error",
                "Invalid password."
        );

        model.addAttribute(
                "defaultUsername",
                "admin"
        );

        return "login";
    }

    // =====================================================
    // DASHBOARD
    // URL: /dashboard
    // =====================================================

    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession session,
            Model model) {

        // -------------------------------------------------
        // GET LOGGED-IN USER
        // -------------------------------------------------

        User loggedInUser =
                (User) session.getAttribute(
                        "loggedInUser"
                );

        // -------------------------------------------------
        // LOGIN REQUIRED
        // -------------------------------------------------

        if (loggedInUser == null) {

            return "redirect:/login";
        }

        // -------------------------------------------------
        // USER
        // -------------------------------------------------

        model.addAttribute(
                "loggedInUser",
                loggedInUser
        );

        // -------------------------------------------------
        // STUDENT COUNT
        // -------------------------------------------------

        model.addAttribute(
                "studentCount",
                studentRepository.count()
        );

        // -------------------------------------------------
        // TEACHER COUNT
        // -------------------------------------------------

        model.addAttribute(
                "teacherCount",
                teacherRepository.count()
        );

        // -------------------------------------------------
        // COURSE COUNT
        // -------------------------------------------------

        model.addAttribute(
                "totalCourses",
                courseRepository.count()
        );

        // -------------------------------------------------
        // MARKS COUNT
        // -------------------------------------------------

        model.addAttribute(
                "marksCount",
                marksRepository.count()
        );

        // -------------------------------------------------
        // SHOW DASHBOARD
        // -------------------------------------------------

        return "index";
    }

    // =====================================================
    // PROFILE PAGE
    // URL: /profile
    // =====================================================

    @GetMapping("/profile")
    public String profile(
            HttpSession session,
            Model model) {

        // -------------------------------------------------
        // GET LOGGED-IN USER
        // -------------------------------------------------

        User loggedInUser =
                (User) session.getAttribute(
                        "loggedInUser"
                );

        // -------------------------------------------------
        // LOGIN REQUIRED
        // -------------------------------------------------

        if (loggedInUser == null) {

            return "redirect:/login";
        }

        // -------------------------------------------------
        // SEND USER TO PROFILE PAGE
        // -------------------------------------------------

        model.addAttribute(
                "user",
                loggedInUser
        );

        return "profile";
    }

    // =====================================================
    // CHANGE PASSWORD PAGE
    // URL: /change-password
    // =====================================================

    @GetMapping("/change-password")
    public String changePasswordPage(
            HttpSession session,
            Model model) {

        // -------------------------------------------------
        // GET LOGGED-IN USER
        // -------------------------------------------------

        User loggedInUser =
                (User) session.getAttribute(
                        "loggedInUser"
                );

        // -------------------------------------------------
        // LOGIN REQUIRED
        // -------------------------------------------------

        if (loggedInUser == null) {

            return "redirect:/login";
        }

        return "change-password";
    }

    // =====================================================
    // CHANGE PASSWORD
    // URL: /change-password
    // =====================================================

    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session,
            Model model) {

        // -------------------------------------------------
        // GET LOGGED-IN USER
        // -------------------------------------------------

        User loggedInUser =
                (User) session.getAttribute(
                        "loggedInUser"
                );

        // -------------------------------------------------
        // LOGIN REQUIRED
        // -------------------------------------------------

        if (loggedInUser == null) {

            return "redirect:/login";
        }

        // -------------------------------------------------
        // CLEAN INPUT
        // -------------------------------------------------

        currentPassword = currentPassword.trim();
        newPassword = newPassword.trim();
        confirmPassword = confirmPassword.trim();

        // -------------------------------------------------
        // CURRENT PASSWORD CHECK
        // -------------------------------------------------

        if (!loggedInUser.getPassword().equals(currentPassword)) {

            model.addAttribute(
                    "error",
                    "Current password is incorrect."
            );

            return "change-password";
        }

        // -------------------------------------------------
        // NEW PASSWORD CHECK
        // -------------------------------------------------

        if (newPassword.isEmpty()) {

            model.addAttribute(
                    "error",
                    "New password is required."
            );

            return "change-password";
        }

        // -------------------------------------------------
        // CONFIRM PASSWORD
        // -------------------------------------------------

        if (!newPassword.equals(confirmPassword)) {

            model.addAttribute(
                    "error",
                    "New password and confirm password do not match."
            );

            return "change-password";
        }

        // -------------------------------------------------
        // PREVENT SAME PASSWORD
        // -------------------------------------------------

        if (currentPassword.equals(newPassword)) {

            model.addAttribute(
                    "error",
                    "New password must be different from current password."
            );

            return "change-password";
        }

        // -------------------------------------------------
        // UPDATE PASSWORD
        // -------------------------------------------------

        loggedInUser.setPassword(newPassword);

        userRepository.save(loggedInUser);

        // -------------------------------------------------
        // UPDATE SESSION
        // -------------------------------------------------

        session.setAttribute(
                "loggedInUser",
                loggedInUser
        );

        // -------------------------------------------------
        // SUCCESS MESSAGE
        // -------------------------------------------------

        model.addAttribute(
                "message",
                "Password changed successfully."
        );

        return "change-password";
    }

    // =====================================================
    // LOGOUT
    // URL: /logout
    // =====================================================

    @GetMapping("/logout")
    public String logout(
            HttpSession session) {

        // -------------------------------------------------
        // DESTROY SESSION
        // -------------------------------------------------

        session.invalidate();

        // -------------------------------------------------
        // MOVE TO LOGIN PAGE
        // -------------------------------------------------

        return "redirect:/login";
    }
}