package by.fk8ght.task.auth.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CredentialsRequestDTO {
    @NotBlank
    @Pattern(regexp = "[a-zA-Z0-9_]{3,24}", message = "В логине от 3 до 24 латинских букв, цифр или знаков _")
    private String username;
    @NotBlank
    @Size(min = 8, max = 72, message = "Пароль должен содержать от 8 до 72 символов")
    private String password;
}
