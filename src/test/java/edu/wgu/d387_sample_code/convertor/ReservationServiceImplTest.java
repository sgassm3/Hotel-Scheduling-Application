package edu.wgu.d387_sample_code.convertor;

import edu.wgu.d387_sample_code.entity.ReservationEntity;
import edu.wgu.d387_sample_code.entity.RoomEntity;
import edu.wgu.d387_sample_code.model.request.ReservationRequest;
import edu.wgu.d387_sample_code.model.response.DateRangeRecommendation;
import edu.wgu.d387_sample_code.repository.ReservationRepository;
import edu.wgu.d387_sample_code.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    @Test
    void rejectsCheckoutThatIsNotAfterCheckin() {
        ReservationRequest request = request(12L, "2026-06-10", "2026-06-10");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> reservationService.createReservation(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verifyNoInteractions(roomRepository, reservationRepository);
    }

    @Test
    void rejectsMissingDatesWhenSearchingForAvailableRooms() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> reservationService.findAvailableRooms(null, LocalDate.parse("2026-06-12")));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verifyNoInteractions(roomRepository, reservationRepository);
    }

    @Test
    void returnsNotFoundWhenRoomDoesNotExist() {
        ReservationRequest request = request(12L, "2026-06-10", "2026-06-12");
        when(roomRepository.findByIdForUpdate(12L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> reservationService.createReservation(request));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(reservationRepository, never())
                .existsByRoomEntity_IdAndCheckinLessThanAndCheckoutGreaterThan(any(), any(), any());
    }

    @Test
    void rejectsOverlappingReservation() {
        ReservationRequest request = request(12L, "2026-06-10", "2026-06-12");
        RoomEntity room = room(12L);
        when(roomRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(room));
        when(reservationRepository.existsByRoomEntity_IdAndCheckinLessThanAndCheckoutGreaterThan(
                12L, request.getCheckout(), request.getCheckin())).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> reservationService.createReservation(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        verify(reservationRepository, never()).save(any(ReservationEntity.class));
    }

    @Test
    void savesReservationForAvailableRoom() {
        ReservationRequest request = request(12L, "2026-06-10", "2026-06-12");
        RoomEntity room = room(12L);
        when(roomRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(room));
        when(reservationRepository.existsByRoomEntity_IdAndCheckinLessThanAndCheckoutGreaterThan(
                12L, request.getCheckout(), request.getCheckin())).thenReturn(false);
        when(reservationRepository.save(any(ReservationEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationEntity reservation = reservationService.createReservation(request);

        assertEquals(request.getCheckin(), reservation.getCheckin());
        assertEquals(request.getCheckout(), reservation.getCheckout());
        assertSame(room, reservation.getRoomEntity());
        verify(reservationRepository).save(any(ReservationEntity.class));
    }

    @Test
    void recommendsTheNearestAvailableRangeWithTheSameStayLength() {
        RoomEntity room = room(12L);
        when(roomRepository.findAll()).thenReturn(Collections.singletonList(room));
        when(reservationRepository.findByCheckinLessThanAndCheckoutGreaterThan(any(), any()))
                .thenReturn(Collections.emptyList());

        Optional<DateRangeRecommendation> recommendation = reservationService.findRecommendedDates(
                LocalDate.parse("2027-06-10"), LocalDate.parse("2027-06-12"));

        assertEquals(LocalDate.parse("2027-06-12"), recommendation.get().getCheckin());
        assertEquals(LocalDate.parse("2027-06-14"), recommendation.get().getCheckout());
    }

    @Test
    void returnsOnlyRoomsWithoutOverlappingReservations() {
        RoomEntity reservedRoom = room(12L);
        RoomEntity availableRoom = room(13L);
        ReservationEntity reservation = new ReservationEntity(
                LocalDate.parse("2027-06-10"), LocalDate.parse("2027-06-12"), reservedRoom);
        when(reservationRepository.findByCheckinLessThanAndCheckoutGreaterThan(
                LocalDate.parse("2027-06-12"), LocalDate.parse("2027-06-10")))
                .thenReturn(Collections.singletonList(reservation));
        when(roomRepository.findAll()).thenReturn(Arrays.asList(reservedRoom, availableRoom));

        List<RoomEntity> availableRooms = reservationService.findAvailableRooms(
                LocalDate.parse("2027-06-10"), LocalDate.parse("2027-06-12"));

        assertEquals(Collections.singletonList(availableRoom), availableRooms);
    }

    @Test
    void skipsOverlappingRangesWhenRecommendingDates() {
        RoomEntity room = room(12L);
        ReservationEntity reservation = new ReservationEntity(
                LocalDate.parse("2027-06-12"), LocalDate.parse("2027-06-14"), room);
        when(roomRepository.findAll()).thenReturn(Collections.singletonList(room));
        when(reservationRepository.findByCheckinLessThanAndCheckoutGreaterThan(any(), any()))
                .thenReturn(Collections.singletonList(reservation),
                        Collections.singletonList(reservation), Collections.emptyList());

        Optional<DateRangeRecommendation> recommendation = reservationService.findRecommendedDates(
                LocalDate.parse("2027-06-10"), LocalDate.parse("2027-06-12"));

        assertEquals(LocalDate.parse("2027-06-14"), recommendation.get().getCheckin());
        assertEquals(LocalDate.parse("2027-06-16"), recommendation.get().getCheckout());
        verify(reservationRepository, org.mockito.Mockito.times(3))
                .findByCheckinLessThanAndCheckoutGreaterThan(any(), any());
    }

    @Test
    void returnsNoRecommendationWhenThereAreNoRooms() {
        when(roomRepository.findAll()).thenReturn(Collections.emptyList());

        Optional<DateRangeRecommendation> recommendation = reservationService.findRecommendedDates(
                LocalDate.parse("2027-06-10"), LocalDate.parse("2027-06-12"));

        assertFalse(recommendation.isPresent());
    }

    private ReservationRequest request(Long roomId, String checkin, String checkout) {
        return new ReservationRequest(null, roomId, LocalDate.parse(checkin), LocalDate.parse(checkout));
    }

    private RoomEntity room(Long id) {
        RoomEntity room = new RoomEntity(101, "125");
        room.setId(id);
        return room;
    }
}
