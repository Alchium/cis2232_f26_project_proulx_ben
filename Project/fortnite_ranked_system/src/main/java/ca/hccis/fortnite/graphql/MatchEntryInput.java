package ca.hccis.fortnite.graphql;

import ca.hccis.fortnite.jpa.entity.MatchEntry;
/**
 * GraphQL Input
 *
 * @author BP
 * @since 20261213
 */
public record MatchEntryInput(
        String playerName,
        String currentRank,
        Double rankProgress,
        Integer eliminations,
        Integer placement,
        Boolean win,
        String matchDate,
        String matchTime) {

    public MatchEntry toEntity() {
        MatchEntry e = new MatchEntry();
        e.setPlayerName(playerName);
        e.setCurrentRank(currentRank);
        e.setRankProgress(rankProgress);
        e.setEliminations(eliminations);
        e.setPlacement(placement);
        e.setWin(win);
        e.setMatchDate(matchDate);
        e.setMatchTime(matchTime);
        return e;
    }
}