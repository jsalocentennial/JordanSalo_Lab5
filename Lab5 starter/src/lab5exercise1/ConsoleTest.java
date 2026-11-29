package lab5exercise1;


import java.sql.SQLException;
import java.time.LocalDate;

public class ConsoleTest {

    public static void main(String[] args) throws SQLException {
       GamePlayerQueries queries = new GamePlayerQueries();

        System.out.println("Games in the database:");
        for (Game game : queries.getAllGames()) {
            System.out.println("  " + game);
        }

        // 1. insert a player
        int playerId = queries.addPlayer("Test", "Player", "1 Test St",
                "M1G 3T8", "ON", "416-555-0000");
        System.out.println("Inserted player_id " + playerId);

        // 2. update that player
        Player updated = new Player(playerId, "Updated", "Player",
                "2 Test St", "M1G 3T8", "ON", "416-555-0001");
        System.out.println("Rows updated: " + queries.updatePlayer(updated));

        // 3. record that the player played the first game
        Game firstGame = queries.getAllGames().get(0);
        queries.addPlayerAndGame(playerId, firstGame.gameId(),
                LocalDate.now(), 100);

        System.out.println("Players in the database:");
        for (Player player : queries.getAllPlayers()) {
            System.out.println("  " + player);
        }

        // 4. report for the new player
        System.out.println("Report for player " + playerId + ":");
        for (PlayerGameReport row : queries.getReportForPlayer(playerId)) {
            System.out.println("  " + row);
        }

        queries.close();

    }
}
