package lab5exercise1;

public record Game(int gameId, String gameTitle) {

    // String shown in ListView / ComboBox controls
    @Override
    public String toString() {
        return String.format("%d - %s", gameId, gameTitle);
    }
}

