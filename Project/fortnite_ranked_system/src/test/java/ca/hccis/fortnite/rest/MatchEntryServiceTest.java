package ca.hccis.fortnite.rest;

import ca.hccis.fortnite.jpa.entity.MatchEntry;
import ca.hccis.fortnite.repositories.FortniteMatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the match REST service. The repository is mocked so no
 * database or Spring context is needed.
 *
 * @author BP
 * @since 20261213
 */
@ExtendWith(MockitoExtension.class)
class MatchEntryServiceTest {

    @Mock
    private FortniteMatchRepository repo;

    private MatchEntry buildMatch(Integer id, String player) {
        MatchEntry m = new MatchEntry();
        m.setMatchId(id);
        m.setPlayerName(player);
        m.setCurrentRank("Gold II");
        m.setRankProgress(45.5);
        m.setEliminations(6);
        m.setPlacement(1);
        m.setWin(true);
        m.setMatchDate("2026-12-12");
        m.setMatchTime("15:10:56");
        return m;
    }

    @Test
    void getAll_returnsOkWithAllMatches() {
        when(repo.findAll()).thenReturn(List.of(buildMatch(1, "Player1"), buildMatch(2, "Player2")));
        MatchEntryService service = new MatchEntryService(repo);

        ResponseEntity<List<MatchEntry>> response = service.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Player1", response.getBody().get(0).getPlayerName());
    }

    @Test
    void getAll_returnsNoContentWhenEmpty() {
        when(repo.findAll()).thenReturn(List.of());
        MatchEntryService service = new MatchEntryService(repo);

        ResponseEntity<List<MatchEntry>> response = service.getAll();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void getById_returnsNotFoundWhenMissing() {
        when(repo.findById(99)).thenReturn(Optional.empty());
        MatchEntryService service = new MatchEntryService(repo);

        ResponseEntity<MatchEntry> response = service.getById(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void create_resetsZeroIdToNullSoDatabaseGeneratesIt() {
        when(repo.save(any(MatchEntry.class))).thenAnswer(inv -> inv.getArgument(0));
        MatchEntryService service = new MatchEntryService(repo);

        service.create(buildMatch(0, "Ben"));

        ArgumentCaptor<MatchEntry> captor = ArgumentCaptor.forClass(MatchEntry.class);
        verify(repo).save(captor.capture());
        assertNull(captor.getValue().getMatchId());
    }

    @Test
    void create_returnsCreatedWithLocationOfNewMatch() {
        when(repo.save(any(MatchEntry.class))).thenAnswer(inv -> {
            MatchEntry saved = inv.getArgument(0);
            saved.setMatchId(7);
            return saved;
        });
        MatchEntryService service = new MatchEntryService(repo);

        ResponseEntity<MatchEntry> response = service.create(buildMatch(null, "Ben"));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(Integer.valueOf(7), response.getBody().getMatchId());
        assertEquals("/api/MatchEntryService/v1/matchEntries/7", response.getHeaders().getLocation().toString());
    }

    @Test
    void update_returnsNotFoundWhenMissing() {
        when(repo.existsById(99)).thenReturn(false);
        MatchEntryService service = new MatchEntryService(repo);

        ResponseEntity<MatchEntry> response = service.update(99, buildMatch(null, "Ben"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void delete_returnsNoContentWhenDeleted() {
        MatchEntry existing = buildMatch(5, "Player1");
        when(repo.findById(5)).thenReturn(Optional.of(existing));
        MatchEntryService service = new MatchEntryService(repo);

        ResponseEntity<Void> response = service.delete(5);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(repo).delete(existing);
    }

    @Test
    void delete_returnsNotFoundWhenMatchNotFound() {
        when(repo.findById(99)).thenReturn(Optional.empty());
        MatchEntryService service = new MatchEntryService(repo);

        ResponseEntity<Void> response = service.delete(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(repo, never()).delete(any());
    }
}