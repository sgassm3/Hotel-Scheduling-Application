package edu.wgu.d387_sample_code.model.request;

import org.springframework.format.annotation.DateTimeFormat;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

import java.time.LocalDate;

public class ReservationRequest {

        private Long id;
        @NotNull
        @Positive
        private Long roomId;
        @NotNull
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate checkin;
        @NotNull
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate checkout;

        public ReservationRequest() {
        }

        public ReservationRequest(Long id, Long roomId, LocalDate checkin, LocalDate checkout) {
                this.id = id;
                this.roomId = roomId;
                this.checkin = checkin;
                this.checkout = checkout;
        }

        public Long getId() {
                return id;
        }

        public void setId(Long id) {
                this.id = id;
        }

        public Long getRoomId() {
                return roomId;
        }

        public void setRoomId(Long roomId) {
                this.roomId = roomId;
        }

        public LocalDate getCheckin() {
                return checkin;
        }

        public void setCheckin(LocalDate checkin) {
                this.checkin = checkin;
        }

        public LocalDate getCheckout() {
                return checkout;
        }

        public void setCheckout(LocalDate checkout) {
                this.checkout = checkout;
        }
}
