package movie;

import ioC.HomemadeIoCContainer;
import movies.MovieFinder;
import movies.MovieLister;

public class MainMovies {
    public static void main(String[] args) {
        System.out.println("=== Demo Homemade IoC Container ===\n");

        HomemadeIoCContainer container = new HomemadeIoCContainer("src/main/extendedMovie.xml");

        container.printComposition();

        MovieLister lister = container.getBean(MovieLister.class);

        System.out.println("Movies from default setter injection:");
        System.out.println("  " + lister.getAllMovies());
        System.out.println();

        MovieFinder allFinder = (MovieFinder) container.getBean("allMovieFinder");
        MovieFinder sfFinder  = (MovieFinder) container.getBean("sfMovieFinder");

        System.out.println("Movies from AllMovieFinder by name:");
        System.out.println("  " + allFinder.findAll());
        System.out.println();

        System.out.println("Movies from SFMovieFinder by name:");
        System.out.println("  " + sfFinder.findAll());

    }
}
