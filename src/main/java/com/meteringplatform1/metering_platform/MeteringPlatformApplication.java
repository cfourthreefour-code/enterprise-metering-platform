package com.meteringplatform1.metering_platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.meteringplatform1.meteringplatform", "com.meteringplatform1.metering_platform"})
@EntityScan(basePackages = {"com.meteringplatform1.meteringplatform.entity"})
@EnableJpaRepositories(basePackages = {"com.meteringplatform1.meteringplatform.repository"})
public class MeteringPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(MeteringPlatformApplication.class, args);
	}

}
