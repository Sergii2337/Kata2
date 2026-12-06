package software.ulpgc.io;

import software.ulpgc.model.Game;

import java.util.List;

public interface GameLoader {
    List<Game> loadAllGames();
}
