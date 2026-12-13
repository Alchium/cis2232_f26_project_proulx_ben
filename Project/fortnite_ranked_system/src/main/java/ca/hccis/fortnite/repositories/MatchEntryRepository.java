package ca.hccis.fortnite.repositories;

import ca.hccis.fortnite.jpa.entity.MatchEntry;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchEntryRepository extends CrudRepository<MatchEntry, Integer> {
    List<MatchEntry> findByPlayerNameContainingIgnoreCase(String playerName);
    List<MatchEntry> findByWin(Boolean win);
}