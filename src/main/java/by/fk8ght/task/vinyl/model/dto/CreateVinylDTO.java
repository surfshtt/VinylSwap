package by.fk8ght.task.vinyl.model.dto;

import by.fk8ght.task.vinyl.model.entity.Genre;
import by.fk8ght.task.vinyl.model.entity.Grading;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateVinylDTO {
    @NotBlank
    @Size(max = 80)
    private String artist;
    @NotBlank
    @Size(max = 100)
    private String title;
    @NotNull
    @Min(1900)
    private Integer releaseYear;
    @NotNull
    private Genre genre;
    @NotNull
    private Grading grading;
    @NotNull
    @Min(0)
    @Max(7)
    private Integer cover;
}
