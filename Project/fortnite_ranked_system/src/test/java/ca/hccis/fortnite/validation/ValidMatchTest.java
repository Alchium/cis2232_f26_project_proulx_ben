package ca.hccis.fortnite.validation;

import ca.hccis.fortnite.jpa.entity.MatchEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Sprint 5 business rules on a match. A fixed "now" is
 * used so the tests give the same result on any day.
 *
 * @author BP
 * @since 20261213
 */
class ValidMatchTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 13, 15, 0, 0);

    private MatchEntry match(boolean win, int placement, String date, String time) {
        MatchEntry m = new MatchEntry();
        m.setPlayerName("Ben");
        m.setCurrentRank("Gold II");
        m.setRankProgress(45.5);
        m.setEliminations(6);
        m.setPlacement(placement);
        m.setWin(win);
        m.setMatchDate(date);
        m.setMatchTime(time);
        return m;
    }

    private Map<String, String> check(MatchEntry match) {
        return ValidMatch.Validator.findProblems(match, NOW);
    }

    @Test
    void validMatch_hasNoProblems() {
        assertTrue(check(match(true, 1, "2026-12-01", "12:00:00")).isEmpty());
    }

    @Test
    void win_requiresPlacementOne() {
        Map<String, String> problems = check(match(true, 5, "2026-12-01", "12:00:00"));
        assertTrue(problems.containsKey("placement"));
    }

    @Test
    void placementOne_requiresWin() {
        Map<String, String> problems = check(match(false, 1, "2026-12-01", "12:00:00"));
        assertTrue(problems.containsKey("win"));
    }

    @Test
    void futureDate_isRejected() {
        Map<String, String> problems = check(match(true, 1, "2026-12-14", "12:00:00"));
        assertEquals("Date cannot be in the future", problems.get("matchDate"));
    }

    @Test
    void dateBeforeRankedRelease_isRejected() {
        Map<String, String> problems = check(match(true, 1, "2023-04-30", "12:00:00"));
        assertTrue(problems.containsKey("matchDate"));
    }

    @Test
    void impossibleDate_isRejected() {
        Map<String, String> problems = check(match(true, 1, "2026-02-30", "12:00:00"));
        assertEquals("That date does not exist", problems.get("matchDate"));
    }

    @Test
    void timeLaterToday_isRejected() {
        Map<String, String> problems = check(match(true, 1, "2026-12-13", "16:00:00"));
        assertTrue(problems.containsKey("matchTime"));
    }

    @Test
    void timeEarlierToday_isAccepted() {
        assertTrue(check(match(true, 1, "2026-12-13", "14:00:00")).isEmpty());
    }
}