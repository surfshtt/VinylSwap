package by.fk8ght.task.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DemoController {
    private final Environment environment;

    @GetMapping("/api/demo")
    public boolean isDemo() {
        return environment.matchesProfiles("demo");
    }
}
