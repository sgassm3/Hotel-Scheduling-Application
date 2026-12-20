package edu.wgu.d387_sample_code.convertor;

import edu.wgu.d387_sample_code.entity.ReservationEntity;
import edu.wgu.d387_sample_code.entity.RoomEntity;
import edu.wgu.d387_sample_code.model.request.ReservationRequest;
import edu.wgu.d387_sample_code.model.response.DateRangeRecommendation;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


/**
 * Project: D387 sample code
 * Package: edu.wgu.d387_sample_code.convertor
 * <p>
 * User: carolyn.sher
 * Date: 9/16/2022
 * Time: 6:06 PM
 * <p>
 * Created with IntelliJ IDEA
 * To change this template use File | Settings | File Templates.
 */

public interface ReservationService {
    ReservationEntity createReservation(ReservationRequest reservationRequest);

    List<RoomEntity> findAvailableRooms(LocalDate checkin, LocalDate checkout);

    Optional<DateRangeRecommendation> findRecommendedDates(LocalDate checkin, LocalDate checkout);

}
