package edu.wgu.d387_sample_code.model.response;

import java.time.LocalDate;

public class DateRangeRecommendation {

    private LocalDate checkin;
    private LocalDate checkout;

    public DateRangeRecommendation() {
    }

    public DateRangeRecommendation(LocalDate checkin, LocalDate checkout) {
        this.checkin = checkin;
        this.checkout = checkout;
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
