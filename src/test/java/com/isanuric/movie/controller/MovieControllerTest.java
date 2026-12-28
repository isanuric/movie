package com.isanuric.movie.controller;

import com.isanuric.movie.MovieApplicationTests;
import com.isanuric.movie.entity.Movie;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.http.MediaType;

// use @BeforeAll and @AfterAll for non-static methods.
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MovieControllerTest extends MovieApplicationTests {

    private long id;

    @BeforeAll
    void setUp() {
        id = webTestClient.post()
                .uri("/movie")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\": \"AAA\", \"author\": \"BBB\", \"regisseur\": \"CCC\"}")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(Movie.class)
                .returnResult()
                .getResponseBody()
                .getId();
    }

    @Test
    void findById() {
        webTestClient.get()
                .uri("/id/{id}", id)
                .exchange()
                .expectStatus()
                .isOk();
    }
}
