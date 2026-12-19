package software.ulpgc.io;

import software.ulpgc.model.Game;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class MemoryGameLoader implements GameLoader {

    private final GameParser parser;
    private final String data;
    private final String separator;

    public MemoryGameLoader(GameParser parser, String data, String separator) {
        this.parser = parser;
        this.data = data;
        this.separator = separator;
    }

    @Override
    public List<Game> loadAllGames() {
        InputStream is = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
        try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            return reader.readAllLines().stream()
                    .skip(1)
                    .map(l -> parser.toGame(l, separator))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudieron leer los datos en memoria", e);
        }
    }
}