package by.fk8ght.task.vinyl.model.dto;

import by.fk8ght.task.vinyl.model.entity.Genre;
import by.fk8ght.task.vinyl.model.entity.Grading;
import lombok.Data;

@Data
public class VinylDTO {
    private long id;
    private String artist;
    private String title;
    private int releaseYear;
    private Genre genre;
    private Grading grading;
    private int cover;
    private String owner;
    private boolean listed;
}
