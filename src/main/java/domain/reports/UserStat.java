package domain.reports;

import domain.entities.User;

/**
 * A user together with the number of his or her friends.
 *
 * @param user       the user
 * @param nrPrieteni the number of friends of the user
 */
public record UserStat(User user, long nrPrieteni) {
}
