package ca.hccis.fortnite.rest;

import ca.hccis.fortnite.bo.MatchEntryBO;
import ca.hccis.fortnite.jpa.entity.MatchEntry;
import ca.hccis.fortnite.repositories.FortniteMatchRepository;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//import jakarta.ws.rs.*;
//import jakarta.ws.rs.core.MediaType;
//import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for accessing using REST.
 *
 * @author BJM
 * @since 20251110
 */
@RestController
@RequestMapping("/api/MatchEntryService/v1/matchEntries")
public class MatchEntryService {

    private final FortniteMatchRepository repo;

    @Autowired
    public MatchEntryService(FortniteMatchRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ResponseEntity<List<MatchEntry>> getAll() {

        Iterable<MatchEntry> matchEntriesIterable = repo.findAll();
        List<MatchEntry> matchEntries = new ArrayList<>();
        matchEntriesIterable.forEach(matchEntries::add);

        if (matchEntries == null || matchEntries.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(matchEntries);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchEntry> getById(@PathVariable Integer id) {

        Optional<MatchEntry> theMatch = repo.findById(id);
        Gson gson = new Gson();
        String matchJson = gson.toJson(theMatch.get());
        System.out.println();
        System.out.println(matchJson);
        System.out.println();

        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        return repo.findById(id)
                .map(entity -> {
                    repo.delete(entity);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping
    public ResponseEntity<MatchEntry> create(
            @RequestBody MatchEntry obj) {

        if(obj.getMatchId() != null && obj.getMatchId().equals(0)){
            obj.setMatchId(null);
        }

        MatchEntry saved = repo.save(obj);

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MatchEntry> update(
            @PathVariable Integer id,
            @RequestBody MatchEntry obj) {

        obj.setMatchId(id);
        return ResponseEntity.ok(repo.save(obj));
    }
}