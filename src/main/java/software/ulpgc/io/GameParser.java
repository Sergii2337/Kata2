package software.ulpgc.io;

import software.ulpgc.model.Game;

public class GameParser{

    public Game toGame(String line, String sep){
        try{
            String[] columns = line.split(sep);
            int year = Integer.parseInt(columns[1]);
            return new Game(columns[0], year, columns[2], columns[3]);
        } catch (IllegalArgumentException e){
            throw new IllegalArgumentException("Fila con mal formato: " + line,e);
        }
    }
}
