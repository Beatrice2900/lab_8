package service;

import domain.entities.*;
import domain.exceptions.DuplicateEntityException;
import domain.exceptions.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import repository.Repository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class FriendRequestServiceTest {

    @Mock
    private Repository<Long, User> userRepo;
    @Mock
    private Repository<Tuple<Long, Long>, Friendship> friendshipRepo;
    @Mock
    private Repository<Long, CererePrietenie> requestRepo;
    @Mock
    private FriendshipService friendshipService;

    private FriendRequestService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new FriendRequestService(userRepo, friendshipRepo, requestRepo, friendshipService);
    }

    @Test
    void sendRequestToSelfThrowsValidationException() {
        assertThrows(ValidationException.class, () -> service.sendRequest(1L, 1L));
        verify(requestRepo, never()).save(any());
    }

    @Test
    void sendRequestWhenPendingExistsThrowsDuplicateEntityException() {
        CererePrietenie pending = new CererePrietenie(1L, 1L, 2L, RequestStatus.PENDING, LocalDateTime.now());
        when(requestRepo.findAll(any())).thenReturn(List.of(pending));

        assertThrows(DuplicateEntityException.class, () -> service.sendRequest(2L, 1L));
        verify(requestRepo, never()).save(any());
    }
    @Test
    void approveRequestSetsApprovedAndSavesFriendship() {
        CererePrietenie request = new CererePrietenie(5L, 1L, 2L, RequestStatus.PENDING, LocalDateTime.now());
        when(requestRepo.findOne(5L)).thenReturn(request);

        service.approveRequest(5L, 2L);

        assertEquals(RequestStatus.APPROVED, request.getStatus());
        verify(friendshipService).addFriend(1L, 2L);
        verify(requestRepo).update(request);
    }
    @Test
    void rejectRequestSetsRejectedAndDoesNotSaveFriendship() {
        CererePrietenie request = new CererePrietenie(5L, 1L, 2L, RequestStatus.PENDING, LocalDateTime.now());
        when(requestRepo.findOne(5L)).thenReturn(request);

        service.rejectRequest(5L, 2L);

        assertEquals(RequestStatus.REJECTED, request.getStatus());
        verify(friendshipService, never()).addFriend(any(), any());
        verify(requestRepo).update(request);
    }
}
