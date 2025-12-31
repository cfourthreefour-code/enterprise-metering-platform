package com.meteringplatform1.meteringplatform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.meteringplatform1.metering_platform.MeteringPlatformApplication;

@SpringBootTest(classes = MeteringPlatformApplication.class)
@ActiveProfiles("test")
class MeteringPlatformApplicationTests {

	@Test
	void contextLoads() {
	}

}
