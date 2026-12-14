package kz.university.delivery.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PublicController {

    @GetMapping("/public/status")
    public Map<String, String> status() {
        return Map.of("application", "Жеткізуді басқару жүйесі", "status", "ЖҰМЫС ІСТЕП ТҰР");
    }

    @GetMapping("/admin/ping")
    public Map<String, String> adminPing() {
        return Map.of("message", "Әкімшіге кіруге рұқсат берілді");
    }
}
