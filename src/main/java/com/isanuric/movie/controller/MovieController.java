package com.isanuric.movie.controller;

import com.isanuric.movie.entity.Movie;
import com.isanuric.movie.exception.MovieNotFoundException;
import com.isanuric.movie.repository.MovieRepository;
import com.isanuric.movie.service.PdfService;
import jakarta.persistence.criteria.Predicate;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static java.lang.String.valueOf;

@RestController
public class MovieController {

    private final MovieRepository movieRepository;
    private final PdfService pdfService;

    public MovieController(MovieRepository movieRepository, PdfService pdfService) {
        this.movieRepository = movieRepository;
        this.pdfService = pdfService;
    }

    @GetMapping("/")
    public Map<String, String> root() {
        Map<String, String> map = new HashMap<>();
        map.put("message", "Welcome to movie API!");
        map.put("Date", valueOf(new Date()));
        return map;
    }

    @GetMapping("/status")
    public String getStatus() {
        return "OK";
    }

    @GetMapping("/id/{id}")
    public Movie findById(@PathVariable Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    /** Legacy route, prefer DELETE /movie/{id}. */
    @GetMapping("/id/delete/{id}")
    public void deleteById(@PathVariable Long id) {
        delete(id);
    }

    @DeleteMapping("/movie/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        movieRepository.delete(findById(id));
    }

    @PutMapping("/movie/{id}")
    public Movie update(@PathVariable Long id, @RequestBody @Valid Movie movie) {
        findById(id);
        movie.setId(id);
        return movieRepository.save(movie);
    }

    @GetMapping("/movie/random")
    public Movie random() {
        long count = movieRepository.count();
        if (count == 0) {
            throw new MovieNotFoundException();
        }
        int index = (int) ThreadLocalRandom.current().nextLong(count);
        return movieRepository.findAll(PageRequest.of(index, 1)).stream()
                .findFirst()
                .orElseThrow(MovieNotFoundException::new);
    }

    /** All filters are optional and combined with AND; text filters match substrings, ignoring case. */
    @GetMapping("/movie/search")
    public PagedModel<Movie> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String regisseur,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer releaseYear,
            @RequestParam(required = false) Double minRating,
            @ParameterObject Pageable pageable) {

        Map<String, String> texts = new HashMap<>();
        texts.put("name", name);
        texts.put("author", author);
        texts.put("regisseur", regisseur);
        texts.put("genre", genre);

        Specification<Movie> filter = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            texts.forEach((field, value) -> {
                if (value != null && !value.isBlank()) {
                    String escaped = value.toLowerCase(Locale.ROOT)
                            .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                    predicates.add(cb.like(cb.lower(root.get(field)), "%" + escaped + "%", '\\'));
                }
            });
            if (releaseYear != null) {
                predicates.add(cb.equal(root.get("releaseYear"), releaseYear));
            }
            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"), minRating));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        // capped here: Data REST's pageable resolver ignores spring.data.web.pageable.max-page-size
        // id as last sort key keeps pages stable when other keys tie
        Pageable stable = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                pageable.getSort().and(Sort.by("id")));
        if (stable.getOffset() > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'page' is too large");
        }
        return new PagedModel<>(movieRepository.findAll(filter, stable));
    }

    @GetMapping("/name/{name}")
    public List<Movie> findByName(@PathVariable String name) {
        return movieRepository.findByName(name);
    }

    @GetMapping("/author/{author}")
    public List<Movie> findByAuthor(@PathVariable String author) {
        return movieRepository.findByAuthor(author);
    }

    @GetMapping("/regisseur/{regisseur}")
    public List<Movie> findByRegisseur(@PathVariable String regisseur) {
        return movieRepository.findByRegisseur(regisseur);
    }

    @GetMapping("/movie")
    public Iterable<Movie> findAll() {
        return movieRepository.findAll();
    }

    @PostMapping("/movie")
    public Movie create(@RequestBody @Valid Movie movie) {
        movie.setId(0); // POST always creates; updates go through PUT
        return this.movieRepository.save(movie);
    }


    @PostMapping("/movie-string")
    public Mono<String> getTextString() {
        return pdfService.getTest();
    }

    // TODO: 21.02.22
    @PostMapping("/movie-pdf")
    public Mono<InputStreamResource> createMoviePdf() {

        final Mono<InputStreamResource> pdf = pdfService.getPdf();
        return pdf;
    }
}
