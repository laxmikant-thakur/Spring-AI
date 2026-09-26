package com.laxmi.ai;

import com.laxmi.ai.model.Movie;
import com.laxmi.ai.model.MovieData;
import com.laxmi.ai.model.MovieMatch;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class MovieService {

    private final EmbeddingModel embeddingModel;

    private final List<Movie> moviesEmbeddings = new ArrayList<>();
    private final JsonMapper jsonMapper;

    public MovieService(EmbeddingModel embeddingModel, JsonMapper jsonMapper) {
        this.embeddingModel = embeddingModel;
        this.jsonMapper = jsonMapper;
    }

    @PostConstruct
    public void initializeMovies() throws IOException {
       ClassPathResource resource =
               new ClassPathResource("movies.json");

       InputStream inputStream = resource.getInputStream();

       List<MovieData> moviesDataList = jsonMapper.readValue(
               inputStream, new TypeReference<>(){});

       for(MovieData movieData : moviesDataList) {
           float[] embeddings = embeddingModel.embed(
                   movieData.getDescription());

           Movie movie = new Movie(
                   movieData.getTitle(),
                   movieData.getDescription(),
                   embeddings
           );

           moviesEmbeddings.add(movie);
       }
       inputStream.close();

//       System.out.println(moviesEmbeddings.size() + " movies loaded with embeddings.");
//
//       for(Movie movie : moviesEmbeddings) {
//           System.out.println(Arrays.toString(movie.getEmbedding()));
//       }
    }

    public List<MovieMatch> searchByQuery(String query, int k) {
        float[] userQueryEmbeddings = embeddingModel.embed(query);

        List<MovieMatch> matches = new ArrayList<>();

        for(Movie movie : moviesEmbeddings) {
            double similarity = cosineSimilarity(userQueryEmbeddings, movie.getEmbedding());

            MovieMatch match = new MovieMatch(movie.getTitle(), movie.getDescription(), similarity);

            matches.add(match);
        }

        sortBySimilarity(matches);

        return topKMatches(matches, k);
    }

    public List<MovieMatch> searchByMovie(String title) {
        Movie selectedMovie = findMovie(title);
        List<MovieMatch> matches = new ArrayList<>();

        for(Movie movie : moviesEmbeddings) {

            if(movie.getTitle().equalsIgnoreCase(title)) {
                continue;
            }

            double similarity = cosineSimilarity(selectedMovie.getEmbedding(), movie.getEmbedding());

            MovieMatch match = new MovieMatch(movie.getTitle(), movie.getDescription(), similarity);

            matches.add(match);
        }

        sortBySimilarity(matches);

        return topKMatches(matches, 3);
    }

    private Movie findMovie(String title) {
        for(Movie movie : moviesEmbeddings) {
            if(movie.getTitle().equalsIgnoreCase(title)) {
                return movie;
            }
        }
        throw new IllegalArgumentException("Movie not Found : " + title);
    }

    public double cosineSimilarity(float[] a, float[] b) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for(int i = 0; i < a.length; i++) {
            dotProduct += (a[i] * b[i]);
            normA += (a[i] * a[i]);
            normB += (b[i] * b[i]);
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public void sortBySimilarity(List<MovieMatch> matches) {
        Collections.sort(matches,
                (first, second) -> Double.compare(
                        second.getMatch(),
                        first.getMatch()
                ));
    }

    public List<MovieMatch> topKMatches(List<MovieMatch> matches, int k) {
         if(matches.size() <= k) return matches;

         List<MovieMatch> topMatches = new ArrayList<>();

         for(int i = 0; i < k; i++) {
             topMatches.add(matches.get(i));
         }
         return topMatches;
    }
}
