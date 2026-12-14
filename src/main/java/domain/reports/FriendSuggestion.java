package domain.reports;

import domain.entities.User;

public record FriendSuggestion(User user, long commonFriends) {
}
