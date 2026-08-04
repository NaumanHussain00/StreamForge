package com.streamforge.contentservice.dto;

import com.streamforge.contentservice.entity.Genre;
import com.streamforge.contentservice.entity.VideoStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovieResponse {
    private String id;
    private String title;
    private String description;
    private Genre genre;
    private String director;
    private String cast;
    private int releaseYear;
    private double rating;
    private String thumbnailUrl;
    private int durationMinutes;
    private String videoKey;
    private VideoStatus videoStatus;
    private String hlsUrl;
    private LocalDateTime createdAt;
}