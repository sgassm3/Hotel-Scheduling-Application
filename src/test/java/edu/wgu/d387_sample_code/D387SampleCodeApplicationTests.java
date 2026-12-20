package edu.wgu.d387_sample_code;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:application-tests;DB_CLOSE_DELAY=-1")
class D387SampleCodeApplicationTests {

	@Test
	void contextLoads() {
	}

}
