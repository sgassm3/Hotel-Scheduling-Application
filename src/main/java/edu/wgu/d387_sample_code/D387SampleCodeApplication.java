package edu.wgu.d387_sample_code;

import edu.wgu.d387_sample_code.partB.DisplayWelcomeMessage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

import java.util.Locale;

@SpringBootApplication
public class D387SampleCodeApplication {

	public static void main(String[] args) {
		SpringApplication.run(D387SampleCodeApplication.class, args);

		DisplayWelcomeMessage displayWelcomeMessage = new DisplayWelcomeMessage();

		Thread englishThread = new Thread(() -> {
			Locale locale = Locale.US;
			String welcomeMsgEn = displayWelcomeMessage.getWelcomeMessage(locale);
			System.out.println("English: " + welcomeMsgEn);
		});

		Thread frenchThread = new Thread(() -> {
			Locale locale = Locale.CANADA_FRENCH;
			String welcomeMsgFr = displayWelcomeMessage.getWelcomeMessage(locale);
			System.out.println("French: " + welcomeMsgFr);
		});

		englishThread.start();
		frenchThread.start();

	}

}
