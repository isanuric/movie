package com.isanuric.movie.entity;

// import org.hibernate.annotations.CacheConcurrencyStrategy;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "movie")
// @Cacheable
// @org.hibernate.annotations.Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @NotEmpty(message="Movie's 'name' cannot be null")
    @Size(max = 255, message = "Movie's 'name' must be at most 255 characters")
    private String name;

    @NotEmpty(message="Movie's 'author' cannot be null")
    @Size(max = 255, message = "Movie's 'author' must be at most 255 characters")
    private String author;

    @NotEmpty(message="Movie's 'regisseur' cannot be null")
    @Size(max = 255, message = "Movie's 'regisseur' must be at most 255 characters")
    private String regisseur;

    // optional; "year" alone is a reserved SQL word
    @Min(value = 1888, message = "Movie's 'releaseYear' must be 1888 or later")
    @Max(value = 2100, message = "Movie's 'releaseYear' must be 2100 or earlier")
    private Integer releaseYear;

    @Size(max = 255, message = "Movie's 'genre' must be at most 255 characters")
    private String genre;

    @DecimalMin(value = "0", message = "Movie's 'rating' must be between 0 and 10")
    @DecimalMax(value = "10", message = "Movie's 'rating' must be between 0 and 10")
    private Double rating;

    public Movie() {
    }

    public Movie(String name, String author, String regisseur) {
        this.name = name;
        this.author = author;
        this.regisseur = regisseur;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getRegisseur() {
        return regisseur;
    }

    public void setRegisseur(String regisseur) {
        this.regisseur = regisseur;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }
}
