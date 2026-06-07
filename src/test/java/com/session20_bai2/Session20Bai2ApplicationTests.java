package com.session20_bai2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.session20_bai2.dto.LoginRequest;
import com.session20_bai2.dto.LoginResponse;
import com.session20_bai2.dto.RefreshTokenRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Session20Bai2ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAllScenarios() throws Exception {
        // --- Scenario 1: Login Admin -> See all 4 artworks ---
        LoginRequest adminLogin = new LoginRequest();
        adminLogin.setUsername("admin");
        adminLogin.setPassword("admin123");

        MvcResult adminResult = mockMvc.perform(post("/api/gallery/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ADMIN")))
                .andReturn();

        String adminResponseStr = adminResult.getResponse().getContentAsString();
        LoginResponse adminResponse = objectMapper.readValue(adminResponseStr, LoginResponse.class);
        String adminAccessToken = adminResponse.getAccessToken();

        mockMvc.perform(get("/api/gallery/artworks")
                        .header("Authorization", "Bearer " + adminAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));


        // --- Scenario 2: Login Artist 1 -> See 2 public + 1 own private (Total 3) ---
        LoginRequest artist1Login = new LoginRequest();
        artist1Login.setUsername("artist1");
        artist1Login.setPassword("artist123");

        MvcResult artist1Result = mockMvc.perform(post("/api/gallery/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(artist1Login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ARTIST")))
                .andReturn();

        String artist1ResponseStr = artist1Result.getResponse().getContentAsString();
        LoginResponse artist1Response = objectMapper.readValue(artist1ResponseStr, LoginResponse.class);
        String artist1AccessToken = artist1Response.getAccessToken();
        String artist1RefreshToken = artist1Response.getRefreshToken();

        mockMvc.perform(get("/api/gallery/artworks")
                        .header("Authorization", "Bearer " + artist1AccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].title", hasItems("Tranh Mua Thu Ha Noi", "Biet Thu Mau Luc", "Phong Canh Ruong Bac Thang")))
                .andExpect(jsonPath("$[*].title", not(hasItem("Hoa Huong Duong"))));


        // --- Scenario 3: Request without Access Token -> Return 401 error ---
        mockMvc.perform(get("/api/gallery/artworks"))
                .andExpect(status().isUnauthorized());


        // --- Scenario 4: Logout -> Try to use old Access Token -> Return 401 error ---
        RefreshTokenRequest logoutRequest = new RefreshTokenRequest();
        logoutRequest.setRefreshToken(artist1RefreshToken);

        mockMvc.perform(post("/api/gallery/auth/logout")
                        .header("Authorization", "Bearer " + artist1AccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(logoutRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Đăng xuất thành công!")));

        mockMvc.perform(get("/api/gallery/artworks")
                        .header("Authorization", "Bearer " + artist1AccessToken))
                .andExpect(status().isUnauthorized());
    }
}
