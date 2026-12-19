package software.ulpgc;

import software.ulpgc.io.GameLoader;
import software.ulpgc.io.GameParser;
import software.ulpgc.io.MemoryGameLoader;
import software.ulpgc.io.ResourceGameLoader;
import software.ulpgc.io.SummaryWriter;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

public class Main {

    private static final String GAMES_IN_MEMORY = """
            title\tyear\tgenre\tdeveloper
            Elden Ring\t2022\tRPG\tFromSoftware
            Hades\t2020\tRoguelike\tSupergiant Games
            Celeste\t2018\tPlataformas\tMaddy Makes Games
            Baldur's Gate 3\t2023\tRPG\tLarian Studios
            God of War\t2018\tAcción\tSanta Monica Studio
            """;

    private static final String MALFORMED_IN_MEMORY = """
            title\tyear\tgenre\tdeveloper
            Elden Ring\t2022\tRPG\tFromSoftware
            Hades\tdosmil\tRoguelike\tSupergiant Games
            """;

    private static final String ONLY_HEADER_IN_MEMORY = """
            title\tyear\tgenre\tdeveloper
            """;

    public static void main(String[] args) throws IOException {
        GameParser parser = new GameParser();

        System.out.println("--- Recurso TSV -> consola ---");
        show(new ResourceGameLoader(parser, "/games.tsv", "\t"), System.out);

        System.out.println("--- Recurso CSV -> consola ---");
        show(new ResourceGameLoader(parser, "/games.csv", ";"), System.out);

        System.out.println("--- Memoria -> consola ---");
        show(new MemoryGameLoader(parser, GAMES_IN_MEMORY, "\t"), System.out);

        System.out.println("--- Recurso TSV -> summary.txt ---");
        try (OutputStream file = new FileOutputStream("summary.txt")) {
            show(new ResourceGameLoader(parser, "/games.tsv", "\t"), file);
        }
        System.out.println("Resumen escrito en summary.txt");

        System.out.println("--- Recurso reordenado -> consola ---");
        show(new ResourceGameLoader(parser, "/games_reordered.tsv", "\t"), System.out);

        System.out.println("--- Recurso inexistente ---");
        show(new ResourceGameLoader(parser, "/noexiste.tsv", "\t"), System.out);

        System.out.println("--- Memoria solo con cabecera ---");
        show(new MemoryGameLoader(parser, ONLY_HEADER_IN_MEMORY, "\t"), System.out);

        System.out.println("--- Memoria con una fila mal formada ---");
        show(new MemoryGameLoader(parser, MALFORMED_IN_MEMORY, "\t"), System.out);
    }

    private static void show(GameLoader loader, OutputStream output) {
        try {
            Map<String, Long> gamesByGenre = new GameStatistics(loader.loadAllGames()).countByGenre();
            new SummaryWriter(gamesByGenre, output).write();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}