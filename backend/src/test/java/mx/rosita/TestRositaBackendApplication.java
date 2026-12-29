package mx.rosita;

import org.springframework.boot.SpringApplication;

public class TestRositaBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(RositaBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
