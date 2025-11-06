package it.roninsoft.freegames;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FreeGameNotifierApplication {

	public static void main(String[] args) {
		SpringApplication.run(FreeGameNotifierApplication.class, args);
	}

}
