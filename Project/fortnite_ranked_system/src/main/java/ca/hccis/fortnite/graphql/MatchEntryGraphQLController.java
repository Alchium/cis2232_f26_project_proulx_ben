package ca.hccis.fortnite.graphql;

import ca.hccis.fortnite.bo.MatchEntryBO;
import ca.hccis.fortnite.jpa.entity.MatchEntry;
import ca.hccis.fortnite.repositories.MatchEntryRepository;
import ca.hccis.fortnite.util.CisUtility;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
/**
 * GraphQL Controller
 *
 * @author BP
 * @since 20261213
 */
@Controller
public class MatchEntryGraphQLController {

    private final MatchEntryRepository repo;

    public MatchEntryGraphQLController(MatchEntryRepository repo) {
        this.repo = repo;
    }

    // ---------- Queries ----------

    @QueryMapping
    public List<MatchEntry> matches() {
        List<MatchEntry> all = new ArrayList<>();
        repo.findAll().forEach(all::add);
        return all;
    }

    @QueryMapping
    public MatchEntry matchById(@Argument Integer matchId) {
        return repo.findById(matchId).orElse(null);
    }

    @QueryMapping
    public List<MatchEntry> matchesByPlayer(@Argument String name) {
        return repo.findByPlayerNameContainingIgnoreCase(name);
    }

    @QueryMapping
    public List<MatchEntry> matchesByResult(@Argument Boolean win) {
        return repo.findByWin(win);
    }

    @QueryMapping
    public List<String> playerNames() {
        // Reusing your existing BO/DAO (JDBC) method
        return new MatchEntryBO().getAllPlayerNames();
    }

    // ---------- Mutations ----------

    @MutationMapping
    public MatchEntry createMatch(@Argument MatchEntryInput input) {
        MatchEntry entity = input.toEntity();
        applyDefaults(entity);
        return repo.save(entity);
    }

    @MutationMapping
    public MatchEntry updateMatch(@Argument Integer matchId, @Argument MatchEntryInput input) {
        if (!repo.existsById(matchId)) {
            return null;
        }
        MatchEntry entity = input.toEntity();
        entity.setMatchId(matchId);   // non-null id => save() performs an UPDATE
        applyDefaults(entity);
        return repo.save(entity);
    }

    @MutationMapping
    public Boolean deleteMatch(@Argument Integer matchId) {
        if (!repo.existsById(matchId)) {
            return false;
        }
        repo.deleteById(matchId);
        return true;
    }

    // ---------- Helpers ----------

    private void applyDefaults(MatchEntry e) {
        if (e.getMatchDate() == null || e.getMatchDate().isBlank()) {
            e.setMatchDate(CisUtility.getCurrentDate("yyyy-MM-dd"));
        }
        if (e.getMatchTime() == null || e.getMatchTime().isBlank()) {
            e.setMatchTime(CisUtility.getCurrentDate("HH:mm:ss")); // HH = 24-hour, matches your \d{2}:\d{2}:\d{2} pattern
        }
    }
}