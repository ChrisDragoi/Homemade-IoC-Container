package movies;

import java.util.List;

public class AllMovieFinder implements MovieFinder {

    private database.DatabaseAccess databaseAccess;

    public void setDatabaseAccess(database.DatabaseAccess databaseAccess) {
        this.databaseAccess = databaseAccess;
    }
    public List<String> findAll() {
        databaseAccess.fetchAllMovies();
        return List.of("Star Wars", "Interstellar", "Ender's game", "The Lord of the Rings", "The Dark Knight", "The Hobbit");
    }
}
