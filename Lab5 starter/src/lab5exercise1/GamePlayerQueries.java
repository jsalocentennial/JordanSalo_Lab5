package lab5exercise1;

import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class GamePlayerQueries {
    private static final String DATABASE_URL = "jdbc:sqlite:" +
            Path.of(System.getProperty("user.dir"), "gameplayer.db");

    // shared SELECT used by both report queries
    private static final String REPORT_SELECT = """
      SELECT pg.player_game_id, p.player_id,
             p.first_name || ' ' || p.last_name AS player_name,
             g.game_title, pg.playing_date, pg.score
      FROM PlayerAndGame pg
      JOIN Player p ON pg.player_id = p.player_id
      JOIN Game g   ON pg.game_id   = g.game_id
      """;

    private final Connection connection;

    private final PreparedStatement selectAllPlayers;
    private final PreparedStatement insertPlayer;
    private final PreparedStatement updatePlayer;
    private final PreparedStatement selectAllGames;
    private final PreparedStatement insertGame;
    private final PreparedStatement insertPlayerAndGame;
    private final PreparedStatement selectReportByPlayer;
    private final PreparedStatement selectReportAll;

    public GamePlayerQueries() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("foreign_keys", "true");
        connection = DriverManager.getConnection(DATABASE_URL, properties);
        createSchemaIfNeeded();

        selectAllPlayers = connection.prepareStatement(
                "SELECT * FROM Player ORDER BY player_id");

        insertPlayer = connection.prepareStatement("""
         INSERT INTO Player (first_name, last_name, address,
            postal_code, province, phone_number)
         VALUES (?, ?, ?, ?, ?, ?)""", Statement.RETURN_GENERATED_KEYS);

        updatePlayer = connection.prepareStatement("""
         UPDATE Player SET first_name = ?, last_name = ?, address = ?,
            postal_code = ?, province = ?, phone_number = ?
         WHERE player_id = ?""");

        selectAllGames = connection.prepareStatement(
                "SELECT * FROM Game ORDER BY game_title");

        insertGame = connection.prepareStatement(
                "INSERT INTO Game (game_title) VALUES (?)",
                Statement.RETURN_GENERATED_KEYS);

        insertPlayerAndGame = connection.prepareStatement("""
         INSERT INTO PlayerAndGame (game_id, player_id, playing_date, score)
         VALUES (?, ?, ?, ?)""");

        selectReportByPlayer = connection.prepareStatement(REPORT_SELECT +
                " WHERE p.player_id = ? ORDER BY pg.playing_date");

        selectReportAll = connection.prepareStatement(REPORT_SELECT +
                " ORDER BY p.player_id, pg.playing_date");
    }

    private void createSchemaIfNeeded() throws SQLException {
        String[] ddl = {
                """
         CREATE TABLE IF NOT EXISTS Game (
            game_id    INTEGER PRIMARY KEY AUTOINCREMENT,
            game_title VARCHAR(100) NOT NULL UNIQUE)""",
                """
         CREATE TABLE IF NOT EXISTS Player (
            player_id    INTEGER PRIMARY KEY AUTOINCREMENT,
            first_name   VARCHAR(50) NOT NULL,
            last_name    VARCHAR(50) NOT NULL,
            address      VARCHAR(100),
            postal_code  VARCHAR(10),
            province     VARCHAR(30),
            phone_number VARCHAR(20))""",
                """
         CREATE TABLE IF NOT EXISTS PlayerAndGame (
            player_game_id INTEGER PRIMARY KEY AUTOINCREMENT,
            game_id        INTEGER NOT NULL,
            player_id      INTEGER NOT NULL,
            playing_date   DATE    NOT NULL,
            score          INTEGER NOT NULL,
            FOREIGN KEY (game_id)   REFERENCES Game(game_id),
            FOREIGN KEY (player_id) REFERENCES Player(player_id))"""
        };

        for (String sql : ddl) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.executeUpdate();
            }
        }

        // populate Game with the titles played this semester if it is empty
        try (PreparedStatement count =
                     connection.prepareStatement("SELECT COUNT(*) FROM Game");
             ResultSet resultSet = count.executeQuery()) {
            if (resultSet.next() && resultSet.getInt(1) == 0) {
                try (PreparedStatement seed = connection.prepareStatement(
                        "INSERT INTO Game (game_title) VALUES (?)")) {
                    for (String title : new String[] {"Minecraft", "Fortnite",
                            "Rocket League", "Among Us", "Valorant"}) {
                        seed.setString(1, title);
                        seed.executeUpdate();
                    }
                }
            }
        }
    }

    public List<Player> getAllPlayers() throws SQLException {
        List<Player> players = new ArrayList<>();
        try (ResultSet resultSet = selectAllPlayers.executeQuery()) {
            while (resultSet.next()) {
                players.add(new Player(
                        resultSet.getInt("player_id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("address"),
                        resultSet.getString("postal_code"),
                        resultSet.getString("province"),
                        resultSet.getString("phone_number")));
            }
        }
        return players;
    }

    public int addPlayer(String firstName, String lastName, String address,
                         String postalCode, String province, String phoneNumber)
            throws SQLException {

        insertPlayer.setString(1, firstName);
        insertPlayer.setString(2, lastName);
        insertPlayer.setString(3, address);
        insertPlayer.setString(4, postalCode);
        insertPlayer.setString(5, province);
        insertPlayer.setString(6, phoneNumber);
        insertPlayer.executeUpdate();

        try (ResultSet keys = insertPlayer.getGeneratedKeys()) {
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    public int updatePlayer(Player player) throws SQLException {
        updatePlayer.setString(1, player.firstName());
        updatePlayer.setString(2, player.lastName());
        updatePlayer.setString(3, player.address());
        updatePlayer.setString(4, player.postalCode());
        updatePlayer.setString(5, player.province());
        updatePlayer.setString(6, player.phoneNumber());
        updatePlayer.setInt(7, player.playerId());
        return updatePlayer.executeUpdate();
    }


    public List<Game> getAllGames() throws SQLException {
        List<Game> games = new ArrayList<>();
        try (ResultSet resultSet = selectAllGames.executeQuery()) {
            while (resultSet.next()) {
                games.add(new Game(
                        resultSet.getInt("game_id"),
                        resultSet.getString("game_title")));
            }
        }
        return games;
    }

    public int addGame(String gameTitle) throws SQLException {
        insertGame.setString(1, gameTitle);
        insertGame.executeUpdate();

        try (ResultSet keys = insertGame.getGeneratedKeys()) {
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    public int addPlayerAndGame(int playerId, int gameId,
                                LocalDate playingDate, int score) throws SQLException {

        insertPlayerAndGame.setInt(1, gameId);
        insertPlayerAndGame.setInt(2, playerId);
        insertPlayerAndGame.setString(3, playingDate.toString()); // yyyy-MM-dd
        insertPlayerAndGame.setInt(4, score);
        return insertPlayerAndGame.executeUpdate();
    }

    public List<PlayerGameReport> getReportForPlayer(int playerId)
            throws SQLException {
        selectReportByPlayer.setInt(1, playerId);
        return readReport(selectReportByPlayer);
    }

    public List<PlayerGameReport> getReportForAllPlayers() throws SQLException {
        return readReport(selectReportAll);
    }

    private List<PlayerGameReport> readReport(PreparedStatement statement)
            throws SQLException {
        List<PlayerGameReport> rows = new ArrayList<>();
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                rows.add(new PlayerGameReport(
                        resultSet.getInt("player_game_id"),
                        resultSet.getInt("player_id"),
                        resultSet.getString("player_name"),
                        resultSet.getString("game_title"),
                        resultSet.getString("playing_date"),
                        resultSet.getInt("score")));
            }
        }
        return rows;
    }


    public void close() {
        try {
            connection.close();
        }
        catch (SQLException sqlException) {
            sqlException.printStackTrace();
        }
    }


}
