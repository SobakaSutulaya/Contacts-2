package com.example.contacts2.security;

import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserAccountRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    // Страница логина (рендерим свой шаблон)
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Регистрация USER
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult br,
                           Model model) {
        if (users.existsByUsername(form.getUsername())) {
            br.rejectValue("username", "exists", "Логин уже занят");
        }
        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            br.rejectValue("passwordConfirm", "mismatch", "Пароли не совпадают");
        }
        if (br.hasErrors()) {
            return "register";
        }

        UserAccount u = new UserAccount();
        u.setUsername(form.getUsername().trim().toLowerCase());
        u.setPassword(encoder.encode(form.getPassword()));
        u.setRole(Role.USER);
        users.save(u);

        return "redirect:/login?registered";
    }
}
