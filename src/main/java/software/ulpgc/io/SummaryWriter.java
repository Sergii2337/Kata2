package software.ulpgc.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

public class SummaryWriter {

    private final Map<String, Long> summaryGames;
    private final OutputStream destination;

    public SummaryWriter(Map<String, Long> summaryGames,OutputStream destination) {
        this.summaryGames = summaryGames;
        this.destination = destination;
    }

    public void showSummary() {
        try {
            Writer writer = new OutputStreamWriter(destination, StandardCharsets.UTF_8);
            String summary = summaryGames.entrySet().stream().sorted(Map.Entry.comparingByKey())
                    .map(e -> e.getKey() + ": " + e.getValue())
                    .collect(Collectors.joining("\n", "" ,"\n"));
            writer.write(summary);
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException("Cannot write the summary", e);
        }
    }
}