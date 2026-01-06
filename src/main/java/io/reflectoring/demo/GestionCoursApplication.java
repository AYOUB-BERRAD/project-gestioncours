package io.reflectoring.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan({
    "controller",
    "services",
    "repository",
    "io.reflectoring.demo"
})
@EnableJpaRepositories(basePackages = "repository")
public class GestionCoursApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionCoursApplication.class, args);
	}

}
