package rw.utility.utility_billing_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "rw.utility.utility_billing_system.model")
@EnableJpaRepositories(basePackages = "rw.utility.utility_billing_system.repository")
public class UtilityBillingSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(UtilityBillingSystemApplication.class, args);
	}

}
