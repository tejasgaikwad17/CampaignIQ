
package com.campaigniq.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.campaigniq.entity.AppUser;
import com.campaigniq.repository.AppUserRepository;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import com.campaigniq.UserRole;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AppUserRepository appUserRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void testSuccessfulUserRegistration() throws Exception {

		String requestJson = """
				{
				    "username": "testuser",
				    "email": "testuser@example.com",
				    "password": "Password123"
				}
				""";

		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(requestJson))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.username").value("testuser"))
				.andExpect(jsonPath("$.email").value("testuser@example.com"))
				.andExpect(jsonPath("$.message").value("User registered successfully"));

		AppUser savedUser = appUserRepository.findByUsername("testuser").orElseThrow();

		assert passwordEncoder.matches("Password123", savedUser.getPassword());

		assertEquals(UserRole.USER, savedUser.getRole());
	}

	@Test
	void testDuplicateUsernameRegistration() throws Exception {

		AppUser existingUser = new AppUser();

		existingUser.setUsername("existinguser");
		existingUser.setEmail("existing@example.com");
		existingUser.setPassword(passwordEncoder.encode("Password123"));

		appUserRepository.save(existingUser);

		String requestJson = """
				{
				    "username": "existinguser",
				    "email": "newuser@example.com",
				    "password": "Password123"
				}
				""";

		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(requestJson))
				.andExpect(status().isConflict());
	}

	@Test
	void testDuplicateEmailRegistration() throws Exception {

		AppUser existingUser = new AppUser();

		existingUser.setUsername("existinguser");
		existingUser.setEmail("existing@example.com");
		existingUser.setPassword(passwordEncoder.encode("Password123"));

		appUserRepository.save(existingUser);

		String requestJson = """
				{
				    "username": "newuser",
				    "email": "existing@example.com",
				    "password": "Password123"
				}
				""";

		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(requestJson))
				.andExpect(status().isConflict());
	}

	@Test
	void testRegistrationWithInvalidEmail() throws Exception {

		String requestJson = """
				{
				    "username": "testuser",
				    "email": "invalid-email",
				    "password": "Password123"
				}
				""";

		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(requestJson))
				.andExpect(status().isBadRequest());
	}

	@Test
	void testRegistrationWithShortPassword() throws Exception {

		String requestJson = """
				{
				    "username": "testuser",
				    "email": "testuser@example.com",
				    "password": "123"
				}
				""";

		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(requestJson))
				.andExpect(status().isBadRequest());
	}

	@Test
	void testRegistrationWithMissingUsername() throws Exception {

		String requestJson = """
				{
				    "email": "testuser@example.com",
				    "password": "Password123"
				}
				""";

		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(requestJson))
				.andExpect(status().isBadRequest());
	}

	@Test
	void testAccessCampaignAPIWithValidCredentials() throws Exception {

		AppUser user = new AppUser();

		user.setUsername("authuser");
		user.setEmail("authuser@example.com");
		user.setPassword(passwordEncoder.encode("Password123"));

		appUserRepository.save(user);

		mockMvc.perform(get("/api/campaigns").with(httpBasic("authuser", "Password123"))).andExpect(status().isOk());
	}

	@Test
	void testAccessCampaignAPIWithInvalidCredentials() throws Exception {

		AppUser user = new AppUser();

		user.setUsername("authuser");
		user.setEmail("authuser@example.com");
		user.setPassword(passwordEncoder.encode("Password123"));

		appUserRepository.save(user);

		mockMvc.perform(get("/api/campaigns").with(httpBasic("authuser", "WrongPassword")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void testAccessCampaignAPIWithoutAuthentication() throws Exception {

		mockMvc.perform(get("/api/campaigns")).andExpect(status().isUnauthorized());
	}

}
