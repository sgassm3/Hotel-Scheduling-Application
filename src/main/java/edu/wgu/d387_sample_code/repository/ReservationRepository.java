package edu.wgu.d387_sample_code.repository;


import edu.wgu.d387_sample_code.entity.ReservationEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface ReservationRepository extends CrudRepository<ReservationEntity, Long> {

    List<ReservationEntity> findByCheckinLessThanAndCheckoutGreaterThan(LocalDate checkout, LocalDate checkin);

    boolean existsByRoomEntity_IdAndCheckinLessThanAndCheckoutGreaterThan(
            Long roomId, LocalDate checkout, LocalDate checkin);
}
