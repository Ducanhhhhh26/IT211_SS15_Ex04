package springboot.ex04.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        return "EduLibrary is running. Logged in as: " + authentication.getName();
    }

    @GetMapping("/me")
    public String me(Authentication authentication) {
        return "Authenticated principal: " + authentication.getName();
    }
}

