package service;

import domain.entities.CererePrietenie;
import domain.entities.Friendship;
import domain.entities.RequestStatus;
import domain.entities.Tuple;
import domain.entities.User;
import domain.exceptions.DuplicateEntityException;
import domain.exceptions.ValidationException;
import repository.Repository;
import utils.observer.Observable;
import utils.observer.Observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service that manages the friend requests between the users of the network.
 */
public class FriendRequestService implements Observable {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;
    private final Repository<Long, CererePrietenie> requestRepo;
    private final FriendshipService friendshipService;
    private final List<Observer> observers = new ArrayList<>();

    /**
     * Creates a friend request service.
     *
     * @param userRepo          the repository of users
     * @param friendshipRepo    the repository of friendships
     * @param requestRepo       the repository of friend requests
     * @param friendshipService the service used to create the friendship when a request is approved
     */
    public FriendRequestService(Repository<Long, User> userRepo,
                                Repository<Tuple<Long, Long>, Friendship> friendshipRepo,
                                Repository<Long, CererePrietenie> requestRepo,
                                FriendshipService friendshipService) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.requestRepo = requestRepo;
        this.friendshipService = friendshipService;
    }

    /**
     * Sends a friend request. The request starts with the status PENDING.
     *
     * @param fromId the id of the user who sends the request
     * @param toId   the id of the user who receives it
     * @throws IllegalArgumentException                  if an id is null
     * @throws ValidationException                       if a user sends a request to himself or herself
     * @throws domain.exceptions.EntityNotFoundException if one of the users does not exist
     * @throws DuplicateEntityException                  if the users are already friends or a PENDING
     *                                                   request already exists between them, in any direction
     * @throws domain.exceptions.RepositoryException     if the request cannot be stored
     */
    public void sendRequest(Long fromId, Long toId) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("ids must not be null");
        }
        if (fromId.equals(toId)) {
            throw new ValidationException("A user cannot send a friend request to himself or herself");
        }
        userRepo.findOne(fromId);
        userRepo.findOne(toId);
        if (areFriends(fromId, toId)) {
            throw new DuplicateEntityException("The users are already friends");
        }
        if (hasPendingRequest(fromId, toId)) {
            throw new DuplicateEntityException("A pending friend request already exists between the users");
        }
        requestRepo.save(new CererePrietenie(null, fromId, toId, RequestStatus.PENDING, LocalDateTime.now()));
        notifyObservers();
    }

    /**
     * Approves a friend request. The friendship between the two users is saved.
     *
     * @param requestId   the id of the request
     * @param responderId the id of the user who answers
     * @throws domain.exceptions.EntityNotFoundException if the request does not exist
     * @throws ValidationException                       if the responder is not the receiver of the request
     *                                                   or the request was already answered
     * @throws DuplicateEntityException                  if the users are already friends
     * @throws domain.exceptions.RepositoryException     if the data cannot be updated
     */
    public void approveRequest(Long requestId, Long responderId) {
        CererePrietenie request = getRequestToAnswer(requestId, responderId);
        friendshipService.addFriend(request.getFrom(), request.getTo());
        request.setStatus(RequestStatus.APPROVED);
        requestRepo.update(request);
        notifyObservers();
    }

    /**
     * Rejects a friend request. No friendship is created.
     *
     * @param requestId   the id of the request
     * @param responderId the id of the user who answers
     * @throws domain.exceptions.EntityNotFoundException if the request does not exist
     * @throws ValidationException                       if the responder is not the receiver of the request
     *                                                   or the request was already answered
     * @throws domain.exceptions.RepositoryException     if the data cannot be updated
     */
    public void rejectRequest(Long requestId, Long responderId) {
        CererePrietenie request = getRequestToAnswer(requestId, responderId);
        request.setStatus(RequestStatus.REJECTED);
        requestRepo.update(request);
        notifyObservers();
    }

    /**
     * Returns the friend requests received by a user, with any status.
     *
     * @param userId the id of the receiver
     * @return the requests received by the user
     * @throws domain.exceptions.EntityNotFoundException if the user does not exist
     */
    public List<CererePrietenie> getReceivedRequests(Long userId) {
        userRepo.findOne(userId);
        return requestRepo.findAll(r -> r.getTo().equals(userId));
    }

    private CererePrietenie getRequestToAnswer(Long requestId, Long responderId) {
        CererePrietenie request = requestRepo.findOne(requestId);
        if (!request.getTo().equals(responderId)) {
            throw new ValidationException("Only the receiver of the request can answer it");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("The request was already answered");
        }
        return request;
    }

    private boolean areFriends(Long a, Long b) {
        return !friendshipRepo.findAll(f ->
                (f.getUserId1().equals(a) && f.getUserId2().equals(b))
                        || (f.getUserId1().equals(b) && f.getUserId2().equals(a))).isEmpty();
    }

    private boolean hasPendingRequest(Long a, Long b) {
        return !requestRepo.findAll(r -> r.getStatus() == RequestStatus.PENDING
                && ((r.getFrom().equals(a) && r.getTo().equals(b))
                || (r.getFrom().equals(b) && r.getTo().equals(a)))).isEmpty();
    }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        observers.forEach(Observer::update);
    }
}
