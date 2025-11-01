package ir.guru.reservation.user;

public record UserXerox(UserId id, Username username, EmailAddress email) {

    // TODO: write test
    static UserXerox fromUser(final User user) {
        return new UserXerox(user.getId(), user.getUsername(), user.getEmail());
    }
}
