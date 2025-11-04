package com.example.vulnapp.controller;



import com.example.vulnapp.model.User;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.Base64;

@RestController
public class UserController {

    private final com.example.vulnapp.services.UserService userService;

    public UserController(com.example.vulnapp.services.UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public Map<String,String> login(@RequestParam String username,
                                    @RequestParam String password,
                                    HttpServletResponse resp) {
        Optional<User> maybe = userService.findByUsername(username);
        if (maybe.isPresent() && maybe.get().getPassword().equals(password)) {
            String token = createWeakJwt(username);

            Cookie cookie = new Cookie("SESSIONID", token); // jakarta.servlet.http.Cookie
            cookie.setPath("/");                             // método válido
            // intentionally insecure for lab:
            // cookie.setHttpOnly(false);
            // cookie.setSecure(false);
            resp.addCookie(cookie);

            Map<String,String> m = new HashMap<>();
            m.put("token", token);
            m.put("message", "Logged in as " + username);
            return m;
        } else {
            return Map.of("error", "Invalid credentials");
        }
    }

    // resto de endpoints...
    private String createWeakJwt(String username) {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"sub\":\""+username+"\",\"iat\":"+(System.currentTimeMillis()/1000)+"}").getBytes());
        String signature = "signed_with_secret";
        return header + "." + payload + "." + signature;
    }
}
