package edu.wgu.d387_sample_code.partB;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/api")
public class WelcomeMsgController {

    @Autowired
    private DisplayWelcomeMessage displayWelcomeMessage;

    @GetMapping("/welcome-messageEn")
    public String getWelcomeMessageEn(Locale locale) {
        locale = Locale.US;
        String welcomeMsg = displayWelcomeMessage.getWelcomeMessage(locale);
        return welcomeMsg;
    }

    @GetMapping("/welcome-messageFr")
    public String getWelcomeMessageFr(Locale locale) {
        locale = Locale.CANADA_FRENCH;
        String welcomeMsg = displayWelcomeMessage.getWelcomeMessage(locale);
        return welcomeMsg;
    }

}
