package edu.wgu.d387_sample_code.convertor;

import edu.wgu.d387_sample_code.entity.ReservationEntity;
import edu.wgu.d387_sample_code.entity.RoomEntity;
import edu.wgu.d387_sample_code.model.request.ReservationRequest;
import edu.wgu.d387_sample_code.model.response.DateRangeRecommendation;
import edu.wgu.d387_sample_code.repository.ReservationRepository;
import edu.wgu.d387_sample_code.repository.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ReservationServiceImpl implements ReservationService {

    private static final int RECOMMENDATION_SEARCH_DAYS = 365;

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository, RoomRepository roomRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional
    public ReservationEntity createReservation(ReservationRequest reservationRequest) {
        LocalDate checkin = reservationRequest.getCheckin();
        LocalDate checkout = reservationRequest.getCheckout();
        if (checkin == null || checkout == null || !checkout.isAfter(checkin)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Check-out date must be after check-in date.");
        }

        Long roomId = reservationRequest.getRoomId();
        if (roomId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room ID is required.");
        }

        RoomEntity room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found."));

        boolean roomIsReserved = reservationRepository
                .existsByRoomEntity_IdAndCheckinLessThanAndCheckoutGreaterThan(roomId, checkout, checkin);
        if (roomIsReserved) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Room is not available for the selected dates.");
        }

        ReservationEntity reservation = new ReservationEntity(checkin, checkout, room);
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomEntity> findAvailableRooms(LocalDate checkin, LocalDate checkout) {
        validateDateRange(checkin, checkout);

        Set<Long> reservedRoomIds = new HashSet<>();
        for (ReservationEntity reservation : reservationRepository
                .findByCheckinLessThanAndCheckoutGreaterThan(checkout, checkin)) {
            if (reservation.getRoomEntity() != null) {
                reservedRoomIds.add(reservation.getRoomEntity().getId());
            }
        }

        List<RoomEntity> availableRooms = new ArrayList<>();
        for (RoomEntity room : roomRepository.findAll()) {
            if (!reservedRoomIds.contains(room.getId())) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DateRangeRecommendation> findRecommendedDates(LocalDate checkin, LocalDate checkout) {
        validateDateRange(checkin, checkout);

        long stayLength = ChronoUnit.DAYS.between(checkin, checkout);
        LocalDate firstSuggestedCheckin = checkout.isAfter(LocalDate.now()) ? checkout : LocalDate.now();
        for (int dayOffset = 0; dayOffset <= RECOMMENDATION_SEARCH_DAYS; dayOffset++) {
            LocalDate suggestedCheckin = firstSuggestedCheckin.plusDays(dayOffset);
            LocalDate suggestedCheckout = suggestedCheckin.plusDays(stayLength);
            if (!findAvailableRooms(suggestedCheckin, suggestedCheckout).isEmpty()) {
                return Optional.of(new DateRangeRecommendation(suggestedCheckin, suggestedCheckout));
            }
        }
        return Optional.empty();
    }

    private void validateDateRange(LocalDate checkin, LocalDate checkout) {
        if (checkin == null || checkout == null || !checkout.isAfter(checkin)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Check-out date must be after check-in date.");
        }
    }
}
