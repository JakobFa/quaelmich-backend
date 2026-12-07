package io.github.jakobfa.webtechproject.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import io.github.jakobfa.webtechproject.auth.EmailConfirmationService;
import io.github.jakobfa.webtechproject.auth.InvitationRepository;
import io.github.jakobfa.webtechproject.auth.PendingRegistration;
import io.github.jakobfa.webtechproject.auth.PendingRegistrationRepository;
import io.github.jakobfa.webtechproject.mail.MailService;
import io.github.jakobfa.webtechproject.repository.AppUserRepository;

/** Offene Registrierung: Konto erst nach dem Link aus der Mail, und nur bis zur Obergrenze (hier zwei Konten) */
@SpringBootTest(properties = { "app.registration.confirm-email=true", "app.registration.max-users=2" })
@AutoConfigureMockMvc
class OpenRegistrationTest {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private AppUserRepository users;
	@Autowired
	private PendingRegistrationRepository pending;
	@Autowired
	private InvitationRepository invitations;
	@Autowired
	private EmailConfirmationService confirmations;

	@MockitoBean
	private MailService mailService;

	@BeforeEach
	void emptyDatabase() {
		invitations.deleteAll();
		pending.deleteAll();
		users.deleteAll();
		when(mailService.frontendUrl(anyString())).thenAnswer(call -> "https://quaelmich.com" + call.getArgument(0));
		when(mailService.send(anyString(), anyString(), anyString(), anyString())).thenReturn(true);
	}

	private ResultActions send(String path, String json) throws Exception {
		return mockMvc.perform(
				post(path)
						.contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private ResultActions register(String email, String password) throws Exception {
		return send("/auth/register", "{ \"email\": \"%s\", \"password\": \"%s\" }".formatted(email, password));
	}

	private ResultActions login(String email, String password) throws Exception {
		return send("/auth/login", "{ \"email\": \"%s\", \"password\": \"%s\" }".formatted(email, password));
	}

	private ResultActions confirm(String token) throws Exception {
		return send("/auth/register/confirm", "{ \"token\": \"%s\" }".formatted(token));
	}

	private String tokenFromMail(String email) {
		ArgumentCaptor<String> text = ArgumentCaptor.forClass(String.class);
		verify(mailService, atLeastOnce()).send(eq(email), anyString(), text.capture(), anyString());
		return text.getValue().substring(text.getValue().indexOf("token=") + 6).split("\\s")[0];
	}

	private void createAccount(String email) throws Exception {
		register(email, "geheim1234").andExpect(status().isAccepted());
		confirm(tokenFromMail(email)).andExpect(status().isCreated());
	}

	@Test
	void theAccountExistsOnlyAfterTheLinkWasConfirmed() throws Exception {
		register("Lina@Example.com", "geheim1234").andExpect(status().isAccepted())
				.andExpect(jsonPath("$.token").doesNotExist());
		login("lina@example.com", "geheim1234").andExpect(status().isUnauthorized());
		assertThat(users.count()).isZero();

		String token = tokenFromMail("lina@example.com");
		confirm(token).andExpect(status().isCreated()).andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.email").value("lina@example.com"));

		login("lina@example.com", "geheim1234").andExpect(status().isOk());
		confirm(token).andExpect(status().isBadRequest()); // nur einmal
		register("lina@example.com", "geheim1234").andExpect(status().isConflict());
	}

	@Test
	void eachLinkBelongsToItsOwnPassword() throws Exception {
		register("lina@example.com", "linas-passwort");
		String linasLink = tokenFromMail("lina@example.com");
		register("lina@example.com", "fremdes-passwort"); // jemand anderes gibt dieselbe Adresse an
		String otherLink = tokenFromMail("lina@example.com");

		confirm(linasLink).andExpect(status().isCreated());

		login("lina@example.com", "linas-passwort").andExpect(status().isOk());
		login("lina@example.com", "fremdes-passwort").andExpect(status().isUnauthorized());
		confirm(otherLink).andExpect(status().isBadRequest());
	}

	@Test
	void unknownAndExpiredLinksDoNotWorkAndExpiredOnesAreDeleted() throws Exception {
		confirm("gibt-es-nicht").andExpect(status().isBadRequest());

		pending.save(new PendingRegistration("alt@example.com", "hash",
				"0".repeat(64), Instant.now().minusSeconds(60)));
		register("neu@example.com", "geheim1234");
		confirmations.purgeExpired();

		assertThat(pending.findAll()).extracting(PendingRegistration::getEmail).containsExactly("neu@example.com");
	}

	@Test
	void nothingIsStoredWhenTheMailCannotBeSent() throws Exception {
		when(mailService.send(anyString(), anyString(), anyString(), anyString())).thenReturn(false);

		register("lina@example.com", "geheim1234").andExpect(status().isBadGateway());

		assertThat(pending.count()).isZero();
	}

	@Test
	void whenAllPlacesAreTakenOnlyInvitationsWork() throws Exception {
		createAccount("eins@example.com");
		register("zu-spaet@example.com", "geheim1234").andExpect(status().isAccepted());
		String late = tokenFromMail("zu-spaet@example.com");
		mockMvc.perform(get("/auth/registration")).andExpect(jsonPath("$.inviteRequired").value(false))
				.andExpect(jsonPath("$.full").value(false));
		createAccount("zwei@example.com");

		mockMvc.perform(get("/auth/registration")).andExpect(jsonPath("$.inviteRequired").value(true))
				.andExpect(jsonPath("$.full").value(true));
		register("drei@example.com", "geheim1234").andExpect(status().isForbidden());
		confirm(late).andExpect(status().isForbidden());

		String code = JsonPath.read(mockMvc.perform(
				post("/internal/invitations")
						.header("X-Admin-Token", "test-admin-token").contentType(MediaType.APPLICATION_JSON)
						.content("{ \"note\": \"Drei\" }"))
				.andReturn().getResponse().getContentAsString(), "$.code");
		send("/auth/register", "{ \"email\": \"drei@example.com\", \"password\": \"geheim1234\", \"inviteCode\": \"%s\" }"
				.formatted(code)).andExpect(status().isCreated()).andExpect(jsonPath("$.token").isNotEmpty());
	}

}
