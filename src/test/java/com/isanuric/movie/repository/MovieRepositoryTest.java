package com.isanuric.movie.repository;

import com.isanuric.movie.entity.Movie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

// @DataJpaTest will disable full auto-configuration and instead apply only configuration
// relevant to JPA tests. By default, it will use an embedded, in-memory H2 database instead of
// the one declared in the configuration file.
// By default, tests using @DataJpaTest are transactional and roll back at the end of each test.
@DataJpaTest
class MovieRepositoryTest {

    @Autowired
    private MovieRepository movieRepository;

    private long id;

    @BeforeEach
    void setup() {
        id = movieRepository.save(new Movie("Taxi Driver", "Paul Schrader", "Martin Scorsese")).getId();
    }

    @AfterEach
    void teardown() {
        movieRepository.deleteAll();
    }

    @Test
    void findById() {
        Movie movie = movieRepository.findById(id);
        assertEquals("Taxi Driver", movie.getName());
        assertEquals("Paul Schrader", movie.getAuthor());
        assertEquals("Martin Scorsese", movie.getRegisseur());
    }

}
