package edu.wgu.d387_sample_code.partB;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TimezoneController {
    private TimezoneConversion timezoneConversion;

    @Autowired
    public TimezoneController(TimezoneConversion timezoneConversion) {
        this.timezoneConversion = timezoneConversion;
    }

    @GetMapping("/Timezone")
    public String getTimeConverson() {
        String timeConv1 = timezoneConversion.getTimezoneConversion();
        return  timeConv1;
    }
}
