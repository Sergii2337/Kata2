package software.ulpgc;

import software.ulpgc.io.FileGameLoader;
import software.ulpgc.io.GameLoader;
import software.ulpgc.io.ResourceGameLoader;
import software.ulpgc.io.SummaryWriter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        System.out.println("--- Recurso TSV -> consola ---");
        show(new ResourceGameLoader("/games.tsv", "\t"), System.out);

        System.out.println("--- Recurso CSV -> consola ---");
        show(new ResourceGameLoader("/games.csv", ";"), System.out);

        System.out.println("--- Fichero TSV -> consola ---");
        show(new FileGameLoader(new File("src/main/resources/games.tsv"), "\t"), System.out);

        System.out.println("--- Recurso TSV -> memoria ---");
        ByteArrayOutputStream memory = new ByteArrayOutputStream();
        show(new ResourceGameLoader("/games.tsv", "\t"), memory);
        String summaryInMemory = memory.toString(StandardCharsets.UTF_8);
        System.out.print(summaryInMemory);
        System.out.println("Bytes guardados en memoria: " + memory.size());

        System.out.println("--- Recurso reordenado -> consola ---");
        show(new ResourceGameLoader("/games_reordered.tsv", "\t"), System.out);

        System.out.println("--- Recurso inexistente ---");
        show(new ResourceGameLoader("/noexiste.tsv", "\t"), System.out);

        System.out.println("--- Fichero inexistente ---");
        show(new FileGameLoader(new File("src/main/resources/noexiste.tsv"), "\t"), System.out);

        System.out.println("--- Recurso vacío ---");
        show(new ResourceGameLoader("/empty.tsv", "\t"), System.out);

        System.out.println("--- Fila mal formada ---");
        show(new ResourceGameLoader("/malformed.tsv", "\t"), System.out);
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