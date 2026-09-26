package com.laxmi.ai;

import com.laxmi.ai.model.MovieMatch;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
public class MovieController {

    private final MovieService movieService;
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/query")
    public List<MovieMatch> searchByQuery(@RequestBody String query) {
        return movieService.searchByQuery(query, 3);
    }

    @GetMapping("/movie")
    public List<MovieMatch> searchByMovie(@RequestBody String title) {
        return movieService.searchByMovie(title);
    }
}
