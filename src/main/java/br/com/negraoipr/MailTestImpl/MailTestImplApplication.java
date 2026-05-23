package br.com.negraoipr.MailTestImpl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MailTestImplApplication {

	public static void main(String[] args) {
		SpringApplication.run(MailTestImplApplication.class, args);
	}

}
