package software.ulpgc.io;

import software.ulpgc.model.Game;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class FileGameLoader implements GameLoader {

    private final File file;
    private final String separator;

    public FileGameLoader(File file, String separator) {
        this.file = file;
        this.separator = separator;
    }

    @Override
    public List<Game> loadAllGames() {
        try (InputStream is = new FileInputStream(file)) {
            Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8);
            return reader.readAllLines().stream()
                    .skip(1)
                    .map(this::toGame)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read games resource: " + file, e);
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
