package edu.wgu.d387_sample_code.rest;

import edu.wgu.d387_sample_code.convertor.ReservationService;
import edu.wgu.d387_sample_code.convertor.RoomEntityToReservableRoomResponseConverter;
import edu.wgu.d387_sample_code.entity.ReservationEntity;
import edu.wgu.d387_sample_code.entity.RoomEntity;
import edu.wgu.d387_sample_code.model.request.ReservationRequest;
import edu.wgu.d387_sample_code.model.response.DateRangeRecommendation;
import edu.wgu.d387_sample_code.model.response.ReservableRoomResponse;
import edu.wgu.d387_sample_code.model.response.ReservationResponse;
import edu.wgu.d387_sample_code.repository.RoomRepository;
import org.springframework.core.convert.ConversionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(ResourceConstants.ROOM_RESERVATION_V1)
@CrossOrigin
public class ReservationResource {

    private final RoomRepository roomRepository;
    private final ConversionService conversionService;
    private final RoomEntityToReservableRoomResponseConverter roomConverter;
    private final ReservationService reservationService;

    public ReservationResource(RoomRepository roomRepository,
                               ConversionService conversionService,
                               RoomEntityToReservableRoomResponseConverter roomConverter,
                               ReservationService reservationService) {
        this.roomRepository = roomRepository;
        this.conversionService = conversionService;
        this.roomConverter = roomConverter;
        this.reservationService = reservationService;
    }

    @RequestMapping(path = "", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<ReservableRoomResponse> getAvailableRooms(
            @RequestParam(value = "checkin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkin,
            @RequestParam(value = "checkout")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkout,
            Pageable pageable) {

        List<RoomEntity> availableRooms = reservationService.findAvailableRooms(checkin, checkout);

        int start = (int) Math.min(pageable.getOffset(), availableRooms.size());
        int end = Math.min(start + pageable.getPageSize(), availableRooms.size());
        List<ReservableRoomResponse> response = new ArrayList<>();
        for (RoomEntity room : availableRooms.subList(start, end)) {
            response.add(roomConverter.convert(room));
        }

        return new PageImpl<>(response, pageable, availableRooms.size());
    }

    @RequestMapping(path = "/recommended-dates", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DateRangeRecommendation> getRecommendedDates(
            @RequestParam(value = "checkin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkin,
            @RequestParam(value = "checkout")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkout) {
        Optional<DateRangeRecommendation> recommendation =
                reservationService.findRecommendedDates(checkin, checkout);
        if (recommendation.isPresent()) {
            return new ResponseEntity<>(recommendation.get(), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @RequestMapping(path = "/{roomId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RoomEntity> getRoomById(@PathVariable Long roomId) {
        return roomRepository.findById(roomId)
                .map(room -> new ResponseEntity<>(room, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @RequestMapping(path = "", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody
                                                                  ReservationRequest reservationRequest) {
        ReservationEntity reservation = reservationService.createReservation(reservationRequest);
        ReservationResponse response = conversionService.convert(reservation, ReservationResponse.class);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @RequestMapping(path = "", method = RequestMethod.PUT, produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReservableRoomResponse> updateReservation(
            @RequestBody ReservationRequest reservationRequest) {
        return new ResponseEntity<>(new ReservableRoomResponse(), HttpStatus.OK);
    }

    @RequestMapping(path = "/{reservationId}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteReservation(@PathVariable long reservationId) {
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
