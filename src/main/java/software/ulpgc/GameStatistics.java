package software.ulpgc;


import software.ulpgc.model.Game;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GameStatistics {

    private final List<Game> games;

    public GameStatistics(List<Game> games) {
        this.games = games;
    }

    public Map<String, Long> countByGenre() {
        return games.stream().collect(Collectors.groupingBy(Game::genre, Collectors.counting()));
    }
}
