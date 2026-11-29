-- gameplayer.sql
-- SQLite schema for COMP228 Lab 5 - Exercise 1 (Players and Games).
-- The application creates these tables automatically on first run,
-- but you can also build the database manually with:
--    sqlite3 gameplayer.db < gameplayer.sql

DROP TABLE IF EXISTS PlayerAndGame;
DROP TABLE IF EXISTS Player;
DROP TABLE IF EXISTS Game;

CREATE TABLE Game
(
   game_id    INTEGER PRIMARY KEY AUTOINCREMENT,
   game_title VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE Player
(
   player_id    INTEGER PRIMARY KEY AUTOINCREMENT,
   first_name   VARCHAR(50)  NOT NULL,
   last_name    VARCHAR(50)  NOT NULL,
   address      VARCHAR(100),
   postal_code  VARCHAR(10),
   province     VARCHAR(30),
   phone_number VARCHAR(20)
);

CREATE TABLE PlayerAndGame
(
   player_game_id INTEGER PRIMARY KEY AUTOINCREMENT,
   game_id        INTEGER NOT NULL,
   player_id      INTEGER NOT NULL,
   playing_date   DATE    NOT NULL,
   score          INTEGER NOT NULL,
   FOREIGN KEY (game_id)   REFERENCES Game(game_id),
   FOREIGN KEY (player_id) REFERENCES Player(player_id)
);

-- Games "played" during this semester
INSERT INTO Game (game_title) VALUES
   ('Minecraft'),
   ('Fortnite'),
   ('Rocket League'),
   ('Among Us'),
   ('Valorant');

-- Sample players
INSERT INTO Player (first_name, last_name, address, postal_code, province, phone_number) VALUES
   ('John', 'Smith', '941 Progress Ave', 'M1G 3T8', 'ON', '416-555-1234'),
   ('Jane', 'Doe',   '123 Main St',      'M5V 2T6', 'ON', '647-555-9876');

-- Sample played games
INSERT INTO PlayerAndGame (game_id, player_id, playing_date, score) VALUES
   (1, 1, '2026-09-15', 1200),
   (3, 1, '2026-10-02', 850),
   (2, 2, '2026-10-20', 2300);
