package org.community.meetup;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:meetup;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CommunityTest {
    @Autowired MockMvc api;

    @Autowired org.springframework.jdbc.core.JdbcTemplate db;

    int reserve(long id, String name) throws Exception {
        return api.perform(put("/api/outings/"+id+"/guests").contentType("application/json")
                .content("{\"nickname\":\""+name+"\"}")).andReturn().getResponse().getStatus();
    }

    @Test void distanceAndFilter() throws Exception {
        assertEquals(111.195, CommunityController.distance(0, 0, 1, 0), 0.01);
        api.perform(get("/api/outings?lat=23.114&lng=113.321&radius=1&nickname=A"))
            .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(-1));
        api.perform(get("/api/outings?lat=91&lng=0&radius=1&nickname=A")).andExpect(status().isBadRequest());
    }

    @Test void onlyOneWinnerForTheLastSeat() throws Exception {
        var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            var a = pool.submit(() -> reserve(-3, "A"));
            var b = pool.submit(() -> reserve(-3, "B"));
            assertEquals(java.util.Set.of(200,409), java.util.Set.of(a.get(),b.get()));
            String winner = a.get()==200 ? "A" : "B";
            assertEquals(200, reserve(-3,winner));
            api.perform(delete("/api/outings/-3/guests").param("nickname", winner)).andExpect(status().isOk());
            assertEquals(200, reserve(-3,"C"));
        } finally { pool.shutdownNow(); }
    }

    @Test void expiredOutingRejectsReservations() throws Exception {
        db.update("UPDATE outings SET starts=0 WHERE id=-2");
        assertEquals(409, reserve(-2,"L"));
    }
}
