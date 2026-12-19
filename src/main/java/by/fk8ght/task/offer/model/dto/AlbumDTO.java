package by.fk8ght.task.offer.model.dto;

import by.fk8ght.task.vinyl.model.entity.Grading;
import lombok.Data;

@Data
public class AlbumDTO {
    private long id;
    private String artist;
    private String title;
    private int releaseYear;
    private Grading grading;
    private int cover;
}
