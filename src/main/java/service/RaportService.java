package service;

import domain.entities.*;
import domain.reports.*;
import repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RaportService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long,Long>, Friendship> friendshipRepo;
    private final Repository<Long, CererePrietenie> requestRepo;

    /**
     * Creates a report service.
     *
     * @param userRepo       the repository of users
     * @param friendshipRepo the repository of friendships
     * @param requestRepo    the repository of friend requests
     */
    public RaportService(Repository<Long, User> userRepo,
                         Repository<Tuple<Long, Long>, Friendship> friendshipRepo,
                         Repository<Long, CererePrietenie> requestRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.requestRepo = requestRepo;
    }

    public List<HistoryEntry> getHistory(Long userId, LocalDate from, LocalDate to){
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both dates must be selected");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must not be after the end date");
        }
        userRepo.findOne(userId);

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        Map<Long, User> users = StreamUtils.stream(userRepo.findAll())
                .collect(Collectors.toMap(User::getId, Function.identity()));

        Stream<HistoryEntry> friendships = StreamUtils.stream(friendshipRepo.findAll())
                .filter(f -> f.getUserId1().equals(userId) || f.getUserId2().equals(userId))
                .map(f -> new HistoryEntry(f.getDate(), HistoryType.FRIENDSHIP,
                        users.get(f.getUserId1().equals(userId) ? f.getUserId2() : f.getUserId1()),
                        null));

        Stream<HistoryEntry> sent = StreamUtils.stream(requestRepo.findAll())
                .filter(r -> r.getFrom().equals(userId))
                .map(r -> new HistoryEntry(r.getDate(), HistoryType.REQUEST_SENT,
                        users.get(r.getTo()), r.getStatus()));

        Stream<HistoryEntry> received = StreamUtils.stream(requestRepo.findAll())
                .filter(r -> r.getTo().equals(userId))
                .map(r -> new HistoryEntry(r.getDate(), HistoryType.REQUEST_RECEIVED,
                        users.get(r.getFrom()), r.getStatus()));

        return Stream.of(friendships, sent, received)
                .flatMap(s -> s)
                .filter(e -> !e.date().isBefore(start) && e.date().isBefore(end))
                .sorted(Comparator.comparing(HistoryEntry::date))
                .collect(Collectors.toList());
    }
    /**
     * Loads all the friendships once and groups them by user.
     * A user without friends is not in the map.
     *
     * @return a map from the id of a user to the ids of his or her friends
     */
    private Map<Long, Set<Long>> friendsByUser() {
        return StreamUtils.stream(friendshipRepo.findAll())
                .flatMap(f -> Stream.of(
                        Map.entry(f.getUserId1(), f.getUserId2()),
                        Map.entry(f.getUserId2(), f.getUserId1())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toSet())));
    }

    /**
     * Returns the users with the most friends. Users with the same number of friends
     * are ordered by last name and then by first name.
     *
     * @param n how many users to return
     * @return at most n users with their number of friends, from the most to the fewest friends
     * @throws IllegalArgumentException              if n is not positive
     * @throws domain.exceptions.RepositoryException if the data cannot be read
     */
    public List<UserStat> getTopUsers(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("N must be greater than 0");
        }
        Map<Long, Set<Long>> friends = friendsByUser();

        return StreamUtils.stream(userRepo.findAll())
                .map(u -> new UserStat(u, friends.getOrDefault(u.getId(), Set.of()).size()))
                .sorted(Comparator.comparingLong(UserStat::nrPrieteni).reversed()
                        .thenComparing(s -> s.user().getLastName())
                        .thenComparing(s -> s.user().getFirstName()))
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Loads all the users once and indexes them by id.
     *
     * @return a map from the id of a user to the user
     */
    private Map<Long, User> usersById() {
        return StreamUtils.stream(userRepo.findAll())
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    /**
     * Returns the friend suggestions of a user: the friends of his or her friends who are not
     * already friends with the user, ordered by the number of common friends, descending.
     * Suggestions with the same number of common friends are ordered by name.
     *
     * @param userId the id of the user
     * @return the suggested users with the number of common friends; empty if there is none
     * @throws domain.exceptions.EntityNotFoundException if the user does not exist
     * @throws domain.exceptions.RepositoryException     if the data cannot be read
     */
    public List<FriendSuggestion> getSuggestions(Long userId) {
        userRepo.findOne(userId);
        Map<Long, Set<Long>> friends = friendsByUser();
        Map<Long, User> users = usersById();
        Set<Long> myFriends = friends.getOrDefault(userId, Set.of());

        return myFriends.stream()
                .flatMap(friendId -> friends.getOrDefault(friendId, Set.of()).stream())
                .filter(id -> !id.equals(userId) && !myFriends.contains(id))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new FriendSuggestion(users.get(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingLong(FriendSuggestion::commonFriends).reversed()
                        .thenComparing(s -> s.user().getLastName())
                        .thenComparing(s -> s.user().getFirstName()))
                .collect(Collectors.toList());
    }


    /**
     * Returns the statistics of a user: the number of his or her friend requests (sent or received)
     * for each status and the number of his or her new friendships for each month.
     * Every status appears in the result, even with the count 0.
     *
     * @param userId the id of the user
     * @return the statistics of the user
     * @throws domain.exceptions.EntityNotFoundException if the user does not exist
     * @throws domain.exceptions.RepositoryException     if the data cannot be read
     */
    public Statistics getStatistics(Long userId) {
        userRepo.findOne(userId);

        Map<RequestStatus, Long> requestCounts = StreamUtils.stream(requestRepo.findAll())
                .filter(r -> r.getFrom().equals(userId) || r.getTo().equals(userId))
                .collect(Collectors.groupingBy(CererePrietenie::getStatus, Collectors.counting()));

        List<StatusCount> perStatus = Arrays.stream(RequestStatus.values())
                .map(s -> new StatusCount(s, requestCounts.getOrDefault(s, 0L)))
                .collect(Collectors.toList());

        List<MonthCount> perMonth = StreamUtils.stream(friendshipRepo.findAll())
                .filter(f -> f.getUserId1().equals(userId) || f.getUserId2().equals(userId))
                .filter(f -> f.getDate() != null)
                .collect(Collectors.groupingBy(f -> YearMonth.from(f.getDate()), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new MonthCount(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(MonthCount::month))
                .collect(Collectors.toList());

        return new Statistics(perStatus, perMonth);
    }
}
