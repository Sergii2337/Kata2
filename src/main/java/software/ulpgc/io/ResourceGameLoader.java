package software.ulpgc.io;

import software.ulpgc.model.Game;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ResourceGameLoader implements GameLoader {

    private final String resourceName;
    private final String separator;

    public ResourceGameLoader(String resourceName, String separator) {
        this.resourceName = resourceName;
        this.separator = separator;
    }

    @Override
    public List<Game> loadAllGames() {
        InputStream resource = getClass().getResourceAsStream(resourceName);
        if (resource == null) {
            throw new IllegalArgumentException("Resource not found: " + resourceName);
        }
        try (Reader reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
            return reader.readAllLines().stream()
                    .skip(1)
                    .map(this::toGame)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read games resource: " + resourceName, e);
        }
    }

    private Game toGame(String line) {
        try {
            String[] columns = line.split(separator);
            int year = Integer.parseInt(columns[1]);
            return new Game(columns[0], year, columns[2], columns[3]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new IllegalArgumentException("Invalid line: " + line, e);
        }
    }
}