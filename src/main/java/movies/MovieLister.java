package movies;

import java.util.List;

public class MovieLister {
    private MovieFinder finder;

    public void setFinder(MovieFinder finder) {
        this.finder = finder;
    }

    public List<String> getAllMovies() {
        return finder.findAll();
    }
}
