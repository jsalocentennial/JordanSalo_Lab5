package lab5exercise1;

public record Player(int playerId, String firstName, String lastName,
                     String address, String postalCode, String province, String phoneNumber) {

    // String shown in ListView / ComboBox controls
    @Override
    public String toString() {
        return String.format("%d - %s, %s", playerId, lastName, firstName);

    }
}

