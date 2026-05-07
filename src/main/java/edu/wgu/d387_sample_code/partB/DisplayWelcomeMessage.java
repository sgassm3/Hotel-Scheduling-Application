package edu.wgu.d387_sample_code.partB;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.ResourceBundle;

@Component
public class DisplayWelcomeMessage {
    public String getWelcomeMessage(Locale locale) {
        ResourceBundle bundle = ResourceBundle.getBundle("welcomeMsgTranslation" , locale);
        return bundle.getString("welcome");
    }
}
