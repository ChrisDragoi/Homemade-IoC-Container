package movie;

import ioC.HomemadeIoCContainer;
import movies.MovieFinder;
import movies.MovieLister;

public class MainMovies {
    public static void main(String[] args) {
        System.out.println("=== Demo Homemade IoC Container ===\n");

        // 🔹 ATENȚIE: adaptează path-ul dacă movie.xml e în alt loc
        // Dacă ai movie.xml în src/main/java/IoC/movie.xml:
        HomemadeIoCContainer container = new HomemadeIoCContainer("src/main/extendedMovie.xml");

        container.printComposition();

        // 1) Luăm MovieLister din container (cu finder-ul setat din XML: allMovieFinder)
        MovieLister lister = container.getBean(MovieLister.class);

        System.out.println("Films from default setter injection:");
        System.out.println("  " + lister.getAllMovies());
        System.out.println();

        MovieFinder allFinder = (MovieFinder) container.getBean("allMovieFinder");
        MovieFinder sfFinder  = (MovieFinder) container.getBean("sfMovieFinder");

        System.out.println("Films from AllMovieFinder by name:");
        System.out.println("  " + allFinder.findAll());
        System.out.println();

        System.out.println("Films from SFMovieFinder by name:");
        System.out.println("  " + sfFinder.findAll());
        System.out.println();

        lister.setFinder(sfFinder);
        System.out.println("Films from the first finder setted by SFMovieFinder by name:");
        System.out.println("  " + lister.getAllMovies());
    }
}
