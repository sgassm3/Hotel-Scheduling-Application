package edu.wgu.d387_sample_code.repository;

import edu.wgu.d387_sample_code.entity.RoomEntity;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;



public interface RoomRepository extends CrudRepository<RoomEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select room from RoomEntity room where room.id = :roomId")
    Optional<RoomEntity> findByIdForUpdate(@Param("roomId") Long roomId);
}
