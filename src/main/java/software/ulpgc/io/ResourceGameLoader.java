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

    private final String fileName;
    private final String separator;
    private final GameParser parser;

    public ResourceGameLoader(GameParser parser, String fileName, String sep) {
        this.parser = parser;
        this.fileName = fileName;
        this.separator = sep;
    }

    @Override
    public List<Game> loadAllGames() {
        InputStream stream = ResourceGameLoader.class.getResourceAsStream(fileName);
        if (stream == null) {
            throw new IllegalArgumentException("Recurso no encontrado: " + fileName);
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return reader.readAllLines().stream()
                    .skip(1)
                    .map(l -> parser.toGame(l, separator))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el recurso: " + fileName, e);
        }
    }
}