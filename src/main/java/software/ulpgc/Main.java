package software.ulpgc;

import software.ulpgc.io.FileGameLoader;
import software.ulpgc.io.GameLoader;
import software.ulpgc.io.SummaryWriter;
import software.ulpgc.io.UrlGameLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.util.Map;

public class Main {

    private static final String RESOURCES = "src/main/resources/";
    private static final String GAMES_URL =
            "https://raw.githubusercontent.com/Sergii2337/kata2/main/src/main/resources/games.csv";

    public static void main(String[] args) throws IOException {
        System.out.println("--- Fichero TSV -> consola ---");
        show(new FileGameLoader(new File(RESOURCES + "games.tsv")), System.out);

        System.out.println("--- URL CSV -> consola ---");
        show(new UrlGameLoader(URI.create(GAMES_URL).toURL()), System.out);

        System.out.println("--- Fichero TSV -> summary.txt ---");
        try (OutputStream file = new FileOutputStream("summary.txt")) {
            show(new FileGameLoader(new File(RESOURCES + "games.tsv")), file);
        }
        System.out.println("Resumen escrito en summary.txt");

        System.out.println("--- Fichero reordenado -> consola ---");
        show(new FileGameLoader(new File(RESOURCES + "games_reordered.tsv")), System.out);

        System.out.println("--- Ruta inexistente ---");
        show(new FileGameLoader(new File(RESOURCES + "noexiste.tsv")), System.out);

        System.out.println("--- URL inexistente ---");
        show(new UrlGameLoader(URI.create(GAMES_URL.replace("games.csv", "noexiste.csv")).toURL()), System.out);

        System.out.println("--- Fichero vacío ---");
        show(new FileGameLoader(new File(RESOURCES + "empty.tsv")), System.out);

        System.out.println("--- Fila mal formada ---");
        show(new FileGameLoader(new File(RESOURCES + "malformed.tsv")), System.out);
    }

    private static void show(GameLoader loader, OutputStream destination) {
        try {
            Map<String, Long> gamesByGenre = new GameStatistics(loader.loadAllGames()).countByGenre();
            new SummaryWriter(gamesByGenre, destination).showSummary();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}