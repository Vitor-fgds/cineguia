package br.com.djvi.cineguia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CineguiaApplication {

	public static void main(String[] args) {
		SpringApplication.run(CineguiaApplication.class, args);
	}

}
