package software.ulpgc.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

public class SummaryWriter {

    private final Map<String, Long> gamesByGenre;
    private final OutputStream output;

    public SummaryWriter(Map<String, Long> gamesByGenre, OutputStream output) {
        this.gamesByGenre = gamesByGenre;
        this.output = output;
    }

    public void write() {
        try {
            Writer writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
            String text = gamesByGenre.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(entry -> entry.getKey() + ": " + entry.getValue())
                    .collect(Collectors.joining("\n", "", "\n"));
            writer.write(text);
            writer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir el resumen", e);
        }
    }
}