package dev.rukoni.quantumshield.sample;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomerRoundTripIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        r.add("spring.datasource.username", POSTGRES::getUsername);
        r.add("spring.datasource.password", POSTGRES::getPassword);
        r.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");
    }

    @LocalServerPort int port;
    @Autowired TestRestTemplate http;
    @Autowired JdbcTemplate jdbc;

    @Test
    void writeThenReadReturnsPlaintext_butColumnStoresCiphertext() {
        var req = new CustomerController.CreateRequest("Alice", "RW-12345");
        var created = http.postForObject("http://localhost:" + port + "/customers", req,
                CustomerController.CustomerView.class);
        assertThat(created.nationalId()).isEqualTo("RW-12345");

        var fetched = http.getForObject("http://localhost:" + port + "/customers/" + created.id(),
                CustomerController.CustomerView.class);
        assertThat(fetched.nationalId()).isEqualTo("RW-12345");

        byte[] raw = jdbc.queryForObject("select national_id from customers where id = ?",
                byte[].class, created.id());
        assertThat(raw).isNotNull();
        assertThat(new String(raw, StandardCharsets.UTF_8)).doesNotContain("RW-12345");
    }
}
