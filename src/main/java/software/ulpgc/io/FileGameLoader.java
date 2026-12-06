package software.ulpgc.io;

import software.ulpgc.model.Game;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class FileGameLoader implements GameLoader {

    private final File file;

    public FileGameLoader(File file) {
        this.file = file;
    }

    private Game toGame(String line) {
        try {
            String[] columns = line.split("\t");
            int year = Integer.parseInt(columns[1]);
            return new Game(columns[0], year, columns[2], columns[3]);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid line: " + line, e);
        }
    }

    @Override
    public List<Game> loadAllGames() {
        try (InputStream is = new FileInputStream(file)) {
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return content.lines().skip(1).map(this::toGame).toList();
        } catch (IOException e) {
            throw new RuntimeException("Cannot read games file: " + file.getPath(), e);
        }
    }
}
