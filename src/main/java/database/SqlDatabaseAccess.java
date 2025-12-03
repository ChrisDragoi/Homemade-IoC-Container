package database;

public class SqlDatabaseAccess implements DatabaseAccess {

    public SqlDatabaseAccess() {
        System.out.println("[SqlDatabaseAccess] instance created");
    }

    @Override
    public void fetchAllMovies() {
        System.out.println("Fetching All Movies from SQL database...");
    }
}
