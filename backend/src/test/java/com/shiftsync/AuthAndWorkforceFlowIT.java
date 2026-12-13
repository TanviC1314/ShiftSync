package com.shiftsync;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Testcontainers
class AuthAndWorkforceFlowIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("shiftsync")
            .withUsername("shiftsync")
            .withPassword("shiftsync");

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void ownerCanRegisterLoginAndManageWorkforce() throws Exception {
        String registerBody = objectMapper.writeValueAsString(Map.of(
                "businessName", "Corner Cafe",
                "ownerFullName", "Jamie Owner",
                "email", "owner@corner.cafe",
                "password", "SuperSecret1",
                "timezone", "UTC"
        ));

        String registerResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.role").value("OWNER"))
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(registerResponse).get("accessToken").asText();

        String locationBody = objectMapper.writeValueAsString(Map.of(
                "name", "Main Street Branch",
                "address", "1 Main Street",
                "timezone", "UTC"
        ));
        String locationResponse = mockMvc.perform(post("/api/locations")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(locationBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long locationId = objectMapper.readTree(locationResponse).get("id").asLong();

        String departmentBody = objectMapper.writeValueAsString(Map.of(
                "name", "Front of House",
                "locationId", locationId
        ));
        mockMvc.perform(post("/api/departments")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(departmentBody))
                .andExpect(status().isCreated());

        String employeeBody = objectMapper.writeValueAsString(Map.of(
                "fullName", "Alex Staff",
                "email", "alex@corner.cafe",
                "phone", "555-0100",
                "temporaryPassword", "TempPass1",
                "role", "STAFF",
                "locationId", locationId,
                "contractType", "PART_TIME",
                "weeklyContractedHours", 20
        ));
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(employeeBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STAFF"));

        mockMvc.perform(get("/api/employees")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Unauthenticated access is rejected
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized());

        // Newly created staff member can log in and see only their own profile
        String staffLoginBody = objectMapper.writeValueAsString(Map.of(
                "email", "alex@corner.cafe",
                "password", "TempPass1"
        ));
        String staffLoginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(staffLoginBody))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String staffToken = objectMapper.readTree(staffLoginResponse).get("accessToken").asText();

        mockMvc.perform(get("/api/employees/me")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Alex Staff"));

        // Staff cannot list all employees
        mockMvc.perform(get("/api/employees")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
    }
}
