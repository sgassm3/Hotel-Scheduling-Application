package edu.wgu.d387_sample_code.repository;

import edu.wgu.d387_sample_code.entity.ReservationEntity;
import edu.wgu.d387_sample_code.entity.RoomEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ReservationRepositoryTest {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Test
    void findsReservationsThatOverlapRequestedDatesAndAllowsAdjacentStays() {
        RoomEntity room = roomRepository.save(new RoomEntity(101, "125"));
        reservationRepository.save(new ReservationEntity(
                LocalDate.parse("2026-06-10"), LocalDate.parse("2026-06-12"), room));

        List<ReservationEntity> overlapping = reservationRepository.findByCheckinLessThanAndCheckoutGreaterThan(
                LocalDate.parse("2026-06-15"), LocalDate.parse("2026-06-11"));

        assertEquals(1, overlapping.size());
        assertTrue(reservationRepository.existsByRoomEntity_IdAndCheckinLessThanAndCheckoutGreaterThan(
                room.getId(), LocalDate.parse("2026-06-15"), LocalDate.parse("2026-06-11")));
        assertFalse(reservationRepository.existsByRoomEntity_IdAndCheckinLessThanAndCheckoutGreaterThan(
                room.getId(), LocalDate.parse("2026-06-15"), LocalDate.parse("2026-06-12")));
    }
}
