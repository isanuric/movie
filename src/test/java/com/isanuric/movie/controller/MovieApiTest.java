package com.isanuric.movie.controller;

import com.isanuric.movie.MovieApplicationTests;
import com.isanuric.movie.entity.Movie;
import com.isanuric.movie.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MovieApiTest extends MovieApplicationTests {

    @Autowired
    private MovieRepository repository;

    private Movie taxi;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        taxi = save("Taxi Driver", "Martin Scorsese", 1976, "Drama", 8.2);
        save("Heat", "Michael Mann", 1995, "Crime", 8.3);
        save("Cars", "John Lasseter", 2006, "Animation", 7.2);
    }

    private Movie save(String name, String regisseur, int year, String genre, double rating) {
        Movie movie = new Movie(name, "author", regisseur);
        movie.setReleaseYear(year);
        movie.setGenre(genre);
        movie.setRating(rating);
        return repository.save(movie);
    }

    private static String json(String name, String extra) {
        return "{\"name\":\"" + name + "\",\"author\":\"a\",\"regisseur\":\"r\"" + extra + "}";
    }

    @Test
    void createStoresOptionalFieldsAndIgnoresClientId() {
        webTestClient.post().uri("/movie").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("Alien", ",\"id\":" + taxi.getId() + ",\"releaseYear\":1979,\"genre\":\"Horror\",\"rating\":8.5"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.releaseYear").isEqualTo(1979)
                .jsonPath("$.genre").isEqualTo("Horror")
                .jsonPath("$.rating").isEqualTo(8.5);

        assertEquals(4, repository.count());
        assertEquals("Taxi Driver", repository.findById(taxi.getId()).getName());
    }

    @ParameterizedTest
    @ValueSource(strings = {",\"rating\":10.1", ",\"rating\":-1", ",\"releaseYear\":1887", ",\"releaseYear\":2101"})
    void createRejectsOutOfRangeValues(String extra) {
        webTestClient.post().uri("/movie").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("Bad", extra))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.errors").isNotEmpty();
    }

    @Test
    void updateReplacesMovie() {
        webTestClient.put().uri("/movie/{id}", taxi.getId()).contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("Taxi Driver 2", ""))
                .exchange()
                .expectStatus().isOk();

        Movie updated = repository.findById(taxi.getId());
        assertEquals("Taxi Driver 2", updated.getName());
        assertEquals(null, updated.getRating());
        assertEquals(3, repository.count());
    }

    @Test
    void updateUnknownIdIs404AndCreatesNothing() {
        webTestClient.put().uri("/movie/999999").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("x", ""))
                .exchange()
                .expectStatus().isNotFound();
        assertEquals(3, repository.count());
    }

    @Test
    void updateRejectsInvalidBody() {
        webTestClient.put().uri("/movie/{id}", taxi.getId()).contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("", ""))
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void deleteRemovesMovieThenReturns404() {
        webTestClient.delete().uri("/movie/{id}", taxi.getId()).exchange().expectStatus().isNoContent();
        assertFalse(repository.existsById(taxi.getId()));
        webTestClient.delete().uri("/movie/{id}", taxi.getId()).exchange().expectStatus().isNotFound();
    }

    @Test
    void legacyDeleteRouteStillWorks() {
        webTestClient.get().uri("/id/delete/{id}", taxi.getId()).exchange().expectStatus().isOk();
        assertEquals(2, repository.count());
    }

    @Test
    void randomReturnsAMovie() {
        webTestClient.get().uri("/movie/random").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isNotEmpty();
    }

    @Test
    void randomOnEmptyCatalogIs404() {
        repository.deleteAll();
        webTestClient.get().uri("/movie/random").exchange().expectStatus().isNotFound();
    }

    @Test
    void searchCombinesFilters() {
        webTestClient.get().uri("/movie/search?regisseur=SCORS&genre=dra&releaseYear=1976&minRating=8")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.page.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].name").isEqualTo("Taxi Driver");
    }

    @Test
    void searchPagesAndSorts() {
        webTestClient.get().uri("/movie/search?size=2&sort=rating,desc")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.page.totalElements").isEqualTo(3)
                .jsonPath("$.content.length()").isEqualTo(2)
                .jsonPath("$.content[0].name").isEqualTo("Heat");
    }

    @Test
    void searchTreatsWildcardsLiterally() {
        webTestClient.get().uri("/movie/search?name={name}", "%")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.page.totalElements").isEqualTo(0);
    }

    @Test
    void searchRejectsUnknownSortAndBadNumber() {
        webTestClient.get().uri("/movie/search?sort=nope").exchange().expectStatus().isBadRequest();
        webTestClient.get().uri("/movie/search?minRating=abc").exchange().expectStatus().isBadRequest();
    }

    @Test
    void apiDocsAndHealthAreServed() {
        webTestClient.get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['/movie/search'].get.parameters[?(@.name == 'page')]").isNotEmpty()
                .jsonPath("$.paths['/movie/{id}'].put").exists();
        webTestClient.get().uri("/swagger-ui/index.html").exchange().expectStatus().isOk();
        webTestClient.get().uri("/actuator/health").exchange().expectStatus().isOk();
    }

    @ParameterizedTest
    @ValueSource(strings = {"desc", "asc"})
    void unratedMoviesSortLast(String direction) {
        repository.save(new Movie("Unrated", "author", "r"));
        webTestClient.get().uri("/movie/search?sort=rating," + direction).exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.content[3].name").isEqualTo("Unrated");
    }

    @Test
    void tiedSortKeysFallBackToId() {
        save("Twin A", "r", 2000, "Drama", 9.9);
        save("Twin B", "r", 2000, "Drama", 9.9);
        webTestClient.get().uri("/movie/search?sort=rating,desc&size=1&page=0").exchange()
                .expectBody().jsonPath("$.content[0].name").isEqualTo("Twin A");
        webTestClient.get().uri("/movie/search?sort=rating,desc&size=1&page=1").exchange()
                .expectBody().jsonPath("$.content[0].name").isEqualTo("Twin B");
    }

    @Test
    void searchPageSizeIsCappedAndHugePageRejected() {
        webTestClient.get().uri("/movie/search?size=500").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.page.size").isEqualTo(100);
        webTestClient.get().uri("/movie/search?page=2147483647&size=100").exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void emptyTextFilterIsIgnored() {
        repository.save(new Movie("No genre", "author", "r"));
        webTestClient.get().uri("/movie/search?genre=").exchange()
                .expectBody().jsonPath("$.page.totalElements").isEqualTo(4);
    }

    @ParameterizedTest
    @ValueSource(strings = {"%", "_", "\\"})
    void searchFindsSpecialCharactersLiterally(String character) {
        repository.save(new Movie("x" + character + "y", "author", "r"));
        webTestClient.get().uri("/movie/search?name={name}", character).exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.page.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].name").isEqualTo("x" + character + "y");
    }

    @Test
    void searchByAuthor() {
        repository.save(new Movie("Hardcore", "Paul Schrader", "r"));
        webTestClient.get().uri("/movie/search?author=schrad").exchange()
                .expectBody()
                .jsonPath("$.page.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].name").isEqualTo("Hardcore");
    }

    @ParameterizedTest
    @ValueSource(strings = {"name", "author", "regisseur", "genre"})
    void createRejectsTooLongText(String field) {
        String body = "{\"name\":\"n\",\"author\":\"a\",\"regisseur\":\"r\",\"genre\":\"g\"}"
                .replaceFirst("\"" + field + "\":\"[^\"]*\"", "\"" + field + "\":\"" + "x".repeat(256) + "\"");
        webTestClient.post().uri("/movie").contentType(MediaType.APPLICATION_JSON).bodyValue(body)
                .exchange()
                .expectStatus().isBadRequest();
        assertEquals(3, repository.count());
    }

    @Test
    void dataRestWritesRejectInvalidValuesWith400() {
        String invalid = json("Bad", ",\"rating\":11");
        webTestClient.post().uri("/movies").contentType(MediaType.APPLICATION_JSON).bodyValue(invalid)
                .exchange().expectStatus().isBadRequest();
        webTestClient.put().uri("/movies/{id}", taxi.getId()).contentType(MediaType.APPLICATION_JSON).bodyValue(invalid)
                .exchange().expectStatus().isBadRequest();
        webTestClient.patch().uri("/movies/{id}", taxi.getId()).contentType(MediaType.APPLICATION_JSON).bodyValue("{\"rating\":11}")
                .exchange().expectStatus().isBadRequest();

        assertEquals(3, repository.count());
        assertEquals(8.2, repository.findById(taxi.getId()).getRating());
    }

    @Test
    void dataRestListIsPaged() {
        for (int i = 0; i < 22; i++) {
            repository.save(new Movie("m" + i, "author", "r"));
        }
        webTestClient.get().uri("/movies").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$._embedded.movies.length()").isEqualTo(20)
                .jsonPath("$.page.totalElements").isEqualTo(25);
    }
}
