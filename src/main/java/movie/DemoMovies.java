package movie;

import movies.AllMovieFinder;
import movies.MovieFinder;
import movies.MovieLister;
import movies.SFMovieFinder;

public class DemoMovies {
    public static void main(String[] args) {
        System.out.println("Demo with movies\n\n");

        MovieFinder sfMovieFinder = new SFMovieFinder();
        MovieFinder generalMovieFinder = new AllMovieFinder();
        MovieLister movieLister = new MovieLister();

        movieLister.setFinder(sfMovieFinder);
        System.out.println(movieLister.getAllMovies()+"\n");

        movieLister.setFinder(generalMovieFinder);
        System.out.println(movieLister.getAllMovies());
    }
}
