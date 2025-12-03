package database;

public class MongoDatabaseAccess implements DatabaseAccess {

    public MongoDatabaseAccess() {
        System.out.println("[MongoDatabaseAccess] instance created");
    }

    @Override
    public void fetchAllMovies() {
        System.out.println("Fetching All Movies from MonoDB database...");
    }
}
