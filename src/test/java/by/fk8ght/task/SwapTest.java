package by.fk8ght.task;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SwapTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;

    private String login;
    private String sender;
    private String recipient;
    private long offered;
    private long requested;

    @BeforeEach
    void setUp() throws Exception {
        login = UUID.randomUUID().toString().substring(0, 8);
        sender = register(login);
        recipient = register(login + "_2");
        offered = addVinyl(sender, "Blue");
        requested = addVinyl(recipient, "Red");
    }

    @Test
    void checkAuthorization() throws Exception {
        mvc.perform(get("/api/vinyl/mine")).andExpect(status().isUnauthorized());
        credentials("login", login, "incorrect").andExpect(status().isUnauthorized());
        credentials("register", login.toUpperCase(), "password").andExpect(status().isConflict());
        credentials("login", login, "password").andExpect(status().isOk()).andExpect(jsonPath("$.token").isString());
        mvc.perform(get("/api/vinyl/mine").header("Authorization", sender)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].owner").value(login));
    }

    @Test
    void searchByArtistAndGenre() throws Exception {
        mvc.perform(get("/api/vinyl").param("search", login + " RED").param("genre", "JAZZ"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(requested));
        mvc.perform(get("/api/vinyl").param("search", login).header("Authorization", recipient))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(offered));
        mvc.perform(get("/api/vinyl").param("search", login).param("genre", "ROCK"))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void searchCyrillicWithoutMatchingCase() throws Exception {
        long id = addVinyl(sender, "Август");
        mvc.perform(get("/api/vinyl").param("search", login + " АВГУСТ"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(id));
    }

    @Test
    void rejectInvalidRequests() throws Exception {
        postJson("/api/vinyl", sender, "{}").andExpect(status().isBadRequest());
        propose(sender, offered, offered).andExpect(status().isBadRequest());
        propose(sender, offered, addVinyl(sender, "Green")).andExpect(status().isBadRequest());
        propose(recipient, offered, requested).andExpect(status().isForbidden());
        propose(sender, offered, Long.MAX_VALUE).andExpect(status().isNotFound());
        listing(recipient, offered, false).andExpect(status().isForbidden());
        long id = offer(sender, offered, requested);
        propose(sender, offered, requested).andExpect(status().isConflict());
        propose(recipient, requested, offered).andExpect(status().isConflict());
        action(sender, id, "accept").andExpect(status().isForbidden());
        action(sender, id, "decline").andExpect(status().isForbidden());
        action(recipient, id, "cancel").andExpect(status().isForbidden());
        assertThat(read(getWithToken("/api/offer", register(login + "_3"))).size()).isZero();
    }

    @Test
    void cancelledAndDeclinedOffersCannotBeAccepted() throws Exception {
        long id = offer(sender, offered, requested);
        action(sender, id, "cancel").andExpect(status().isNoContent());
        action(recipient, id, "accept").andExpect(status().isConflict());
        long otherId = offer(sender, offered, requested);
        action(recipient, otherId, "decline").andExpect(status().isNoContent());
        action(recipient, otherId, "accept").andExpect(status().isConflict());
        getWithToken("/api/offer", sender).andExpect(jsonPath("$[0].status").value("DECLINED"))
                .andExpect(jsonPath("$[1].status").value("CANCELLED"));
    }

    @Test
    void removingListingClosesOffers() throws Exception {
        long id = offer(sender, offered, requested);
        listing(sender, offered, false).andExpect(status().isNoContent());
        propose(sender, offered, requested).andExpect(status().isConflict());
        listing(sender, offered, true).andExpect(status().isNoContent());
        action(recipient, id, "accept").andExpect(status().isConflict());
        getWithToken("/api/offer", recipient).andExpect(jsonPath("$[0].status").value("EXPIRED"));
        propose(sender, offered, requested).andExpect(status().isCreated());
    }

    @Test
    void swapChangesBothOwnersAndClosesRelatedOffers() throws Exception {
        String third = register(login + "_3");
        long spare = addVinyl(third, "Green");
        long id = offer(sender, offered, requested);
        offer(sender, offered, spare);
        offer(third, spare, requested);

        action(recipient, id, "accept").andExpect(status().isNoContent());
        action(recipient, id, "accept").andExpect(status().isConflict());
        getWithToken("/api/vinyl/mine", sender).andExpect(jsonPath("$[0].id").value(requested))
                .andExpect(jsonPath("$[0].listed").value(false));
        getWithToken("/api/vinyl/mine", recipient).andExpect(jsonPath("$[0].id").value(offered))
                .andExpect(jsonPath("$[0].listed").value(false));
        getWithToken("/api/offer", third).andExpect(jsonPath("$[0].status").value("EXPIRED"))
                .andExpect(jsonPath("$[1].status").value("EXPIRED"));
        getWithToken("/api/offer", sender).andExpect(jsonPath("$[1].status").value("ACCEPTED"));
    }

    @Test
    void onlyOneConcurrentSwapCanSucceed() throws Exception {
        String third = register(login + "_3");
        long first = offer(sender, offered, requested);
        long second = offer(third, addVinyl(third, "Gold"), requested);
        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(2);
        try {
            var a = pool.submit(() -> accept(start, first));
            var b = pool.submit(() -> accept(start, second));
            assertThat(new Integer[]{a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(204, 409);
            getWithToken("/api/offer", recipient).andExpect(jsonPath("$[*].status",
                    org.hamcrest.Matchers.containsInAnyOrder("ACCEPTED", "EXPIRED")));
        } finally {
            pool.shutdownNow();
        }
    }

    private int accept(CountDownLatch start, long id) throws Exception {
        start.countDown();
        assertThat(start.await(5, TimeUnit.SECONDS)).isTrue();
        return action(recipient, id, "accept").andReturn().getResponse().getStatus();
    }

    private ResultActions credentials(String path, String username, String password) throws Exception {
        return mvc.perform(post("/api/auth/" + path).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"%s","password":"%s"}
                        """.formatted(username, password)));
    }

    private String register(String username) throws Exception {
        return "Bearer " + read(credentials("register", username, "password").andExpect(status().isCreated()))
                .get("token").asText();
    }

    private long addVinyl(String token, String title) throws Exception {
        return read(postJson("/api/vinyl", token, """
                {"artist":"%s","title":"%s","releaseYear":1980,"genre":"JAZZ","grading":"VG","cover":0}
                """.formatted(login, title)).andExpect(status().isCreated())).get("id").asLong();
    }

    private ResultActions propose(String token, long from, long to) throws Exception {
        return postJson("/api/offer", token, """
                {"offeredId":%d,"requestedId":%d}
                """.formatted(from, to));
    }

    private long offer(String token, long from, long to) throws Exception {
        return read(propose(token, from, to).andExpect(status().isCreated())).get("id").asLong();
    }

    private ResultActions action(String token, long id, String action) throws Exception {
        return mvc.perform(patch("/api/offer/{id}/{action}", id, action).header("Authorization", token));
    }

    private ResultActions listing(String token, long id, boolean listed) throws Exception {
        return mvc.perform(patch("/api/vinyl/{id}", id).param("listed", String.valueOf(listed))
                .header("Authorization", token));
    }

    private ResultActions postJson(String url, String token, String body) throws Exception {
        return mvc.perform(post(url).header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions getWithToken(String url, String token) throws Exception {
        return mvc.perform(get(url).header("Authorization", token)).andExpect(status().isOk());
    }

    private JsonNode read(ResultActions actions) throws Exception {
        return mapper.readTree(actions.andReturn().getResponse().getContentAsByteArray());
    }
}
