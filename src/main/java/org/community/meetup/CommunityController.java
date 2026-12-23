package org.community.meetup;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://127.0.0.1:4182")
public class CommunityController {
    private final JdbcTemplate db;

    public CommunityController(JdbcTemplate db) {
        this.db = db;
    }

    record Plan(@NotBlank @Size(max=50) String title, @NotBlank @Size(max=40) String place,
                @NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
                @NotNull @DecimalMin("-180") @DecimalMax("180") Double lng,
                @Min(1) @Max(100) int capacity, @Min(1) @Max(720) int hours) {}
    record Guest(@NotBlank @Size(max=18) String nickname) {}
    record Outing(long id, String title, String place, double km, long starts,
                  int capacity, int attending, boolean joined, boolean closed) {}

    static double distance(double a, double b, double x, double y) {
        double u = Math.sin(Math.toRadians(a - x) / 2);
        double v = Math.sin(Math.toRadians(b - y) / 2);
        double h = u*u + Math.cos(Math.toRadians(a)) * Math.cos(Math.toRadians(x)) * v*v;
        return 12742 * Math.asin(Math.sqrt(Math.min(1, h)));
    }

    @GetMapping("/outings")
    public List<Outing> nearby(@RequestParam double lat, @RequestParam double lng,
            @RequestParam double radius, @RequestParam String nickname) {
        if (!(Math.abs(lat)<=90 && Math.abs(lng)<=180 && radius>0 && radius<=500))
            throw new ResponseStatusException(BAD_REQUEST, "请检查坐标与半径");
        long now = System.currentTimeMillis();
        return db.query("""
                SELECT o.*, (SELECT COUNT(*) FROM guests WHERE outing=o.id) AS total,
                  EXISTS(SELECT 1 FROM guests WHERE outing=o.id AND nickname=?) AS joined
                FROM outings o ORDER BY starts
                """, (r,i) -> new Outing(r.getLong("id"), r.getString("title"), r.getString("place"),
                distance(lat, lng, r.getDouble("lat"), r.getDouble("lng")), r.getLong("starts"),
                r.getInt("capacity"), r.getInt("total"), r.getBoolean("joined"), r.getLong("starts")<=now),
                nickname.strip()).stream().filter(o -> o.km <= radius)
                .sorted(java.util.Comparator.comparingDouble(Outing::km)).toList();
    }

    @PostMapping("/outings")
    @ResponseStatus(CREATED)
    public void create(@Valid @RequestBody Plan p) {
        db.update("INSERT INTO outings(title,place,lat,lng,capacity,starts) VALUES(?,?,?,?,?,?)",
                p.title.strip(), p.place.strip(), p.lat, p.lng, p.capacity,
                System.currentTimeMillis() + p.hours * 3600000L);
    }

    @PutMapping("/outings/{id}/guests")
    @Transactional
    public void join(@PathVariable long id, @Valid @RequestBody Guest guest) {
        // Serialize reservations on the same outing before counting remaining places.
        var plans = db.query("SELECT capacity,starts FROM outings WHERE id=? FOR UPDATE",
                (r,i) -> new long[]{r.getInt(1),r.getLong(2)}, id);
        if (plans.isEmpty()) throw new ResponseStatusException(NOT_FOUND, "约伴不存在");
        String who = guest.nickname.strip();
        if (db.queryForObject("SELECT COUNT(*) FROM guests WHERE outing=? AND nickname=?",
                Integer.class, id, who)>0) return;
        if (plans.get(0)[1] <= System.currentTimeMillis())
            throw new ResponseStatusException(CONFLICT, "活动已开始");
        if (db.queryForObject("SELECT COUNT(*) FROM guests WHERE outing=?", Integer.class, id)>=plans.get(0)[0])
            throw new ResponseStatusException(CONFLICT, "名额已满");
        db.update("INSERT INTO guests VALUES(?,?)", id, who);
    }

    @DeleteMapping("/outings/{id}/guests")
    public void cancel(@PathVariable long id, @RequestParam String nickname) {
        db.update("DELETE FROM guests WHERE outing=? AND nickname=?", id, nickname.strip());
    }
}
