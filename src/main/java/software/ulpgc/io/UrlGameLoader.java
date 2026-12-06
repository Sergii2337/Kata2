package software.ulpgc.io;

import software.ulpgc.model.Game;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class UrlGameLoader implements GameLoader {

    private final URL url;

    public UrlGameLoader(URL url) {
        this.url = url;
    }

    private Game toGame(String file){
        try {
            String[] columns = file.split(";");
            int year = Integer.parseInt(columns[1]);
            return new Game(columns[0], year, columns[2], columns[3]);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid line" + file, e);
        }
    }

    @Override
    public List<Game> loadAllGames() {
        try (InputStream is = url.openStream()) {
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return content.lines().skip(1).map(this::toGame).toList();
        } catch (IOException e) {
            throw new RuntimeException("Cannot read games file: " + url, e);
        }
    }
}
