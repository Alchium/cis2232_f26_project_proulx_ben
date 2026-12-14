package ca.hccis.fortnite.jpa.entity;

import ca.hccis.fortnite.validation.ValidMatch;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;
/**
 * MatchEntry jpa entity
 *
 * @author BP
 * @since 20261213
 */
@ValidMatch
@Entity
@Table(name = "MatchEntry")
public class MatchEntry {

    //Every valid rank, lowest to highest.  Used by the dropdowns and the reports.
    public static final List<String> RANKS = List.of(
            "Bronze I", "Bronze II", "Bronze III",
            "Silver I", "Silver II", "Silver III",
            "Gold I", "Gold II", "Gold III",
            "Platinum I", "Platinum II", "Platinum III",
            "Diamond I", "Diamond II", "Diamond III",
            "Elite I", "Elite II", "Elite III",
            "Champion I", "Champion II", "Champion III",
            "Unreal");

    //This is added to this jpa entity class as an example of @Transient.  If you add attributes to this
    //class that are not to be persisted to the database, they should be @Transient.
    @Transient
    private String skillsCode;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "matchId", nullable = false)
    private Integer matchId;

    @NotNull(message = "Player Name is required")
    @NotBlank(message = "Player Name is required")
    @Size(max = 100, message = "Player Name cannot exceed 100 characters")
    @Column(name = "playerName", nullable = false, length = 100)
    private String playerName;

    @NotNull(message = "Current Rank is required")
    @Pattern(
            regexp = "^((Bronze|Silver|Gold|Platinum|Diamond|Elite|Champion) (I|II|III)|Unreal)$",
            message = "Rank must be Bronze to Champion (I, II or III), or Unreal"
    )
    @Size(max = 20)
    @Column(name = "currentRank", nullable = false, length = 20)
    private String currentRank;

    @NotNull(message = "Rank Progress is required")
    @DecimalMin(value = "0.0", message = "Rank progress must be at least 0")
    @DecimalMax(value = "100.0", message = "Rank progress cannot exceed 100")
    @Column(name = "rankProgress", nullable = false)
    private double rankProgress;

    @NotNull(message = "Eliminations is required")
    @Min(value = 0, message = "Eliminations must be at least 0")
    @Max(value = 99, message = "Eliminations cannot exceed 99")
    @Column(name = "eliminations")
    private Integer eliminations;

    @NotNull(message = "Placement is required")
    @Min(value = 1, message = "Placement must be at least 1")
    @Max(value = 100, message = "Placement cannot exceed 100")
    @Column(name = "placement")
    private Integer placement;

    @NotNull(message = "Win must be true or false")
    @Column(name = "win")
    private Boolean win;

    @Size(max = 20)
    @NotNull(message = "Date is required")
    @Column(name = "matchDate", nullable = false, length = 20)
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Date must be yyyy-mm-dd")
    private String matchDate;

    @Size(max = 20)
    @NotNull(message = "Time is required")
    @Column(name = "matchTime", nullable = false, length = 20)
    @Pattern(regexp = "([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d", message = "Time must be HH:MM:SS, from 00:00:00 to 23:59:59")
    private String matchTime;

    public Integer getMatchId() {
        return matchId;
    }

    public void setMatchId(Integer matchId) {
        this.matchId = matchId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName == null ? null : playerName.trim();
    }

    public String getCurrentRank() {
        return normalizeRank(currentRank);
    }

    public void setCurrentRank(String currentRank) {
        this.currentRank = normalizeRank(currentRank);
    }

    /**
     * Converts input such as "gold 2" to "Gold II".  Unrecognized values are
     * returned trimmed so that validation can reject them.
     */
    public static String normalizeRank(String rank) {
        if (rank == null) {
            return null;
        }
        String cleaned = rank.trim()
                .replaceAll("\\s+", " ")
                .replaceAll(" 1$", " I")
                .replaceAll(" 2$", " II")
                .replaceAll(" 3$", " III");
        return RANKS.stream()
                .filter(cleaned::equalsIgnoreCase)
                .findFirst()
                .orElse(cleaned);
    }

    public double getRankProgress() {
        return rankProgress;
    }

    public void setRankProgress(double rankProgress) {
        this.rankProgress = rankProgress;
    }

    public Integer getEliminations() {
        return eliminations;
    }

    public void setEliminations(Integer eliminations) {
        this.eliminations = eliminations;
    }

    public Integer getPlacement() {
        return placement;
    }

    public void setPlacement(Integer placement) {
        this.placement = placement;
    }

    public Boolean getWin() {
        return win;
    }

    public void setWin(Boolean win) {
        this.win = win;
    }

    public String getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(String matchDate) {
        this.matchDate = matchDate;
    }

    public String getMatchTime() {
        return matchTime;
    }

    public void setMatchTime(String matchTime) {
        this.matchTime = matchTime;
    }

    @Override
    public String toString() {
        return  "matchId = " + matchId +
                " | playerName = '" + playerName + '\'' +
                " | currentRank = '" + currentRank + '\'' +
                " | rankProgress = " + rankProgress +
                " | eliminations = " + eliminations +
                " | placement = " + placement +
                " | win = " + win +
                " | matchDate = '" + matchDate + '\'' +
                " | matchTime = '" + matchTime + '\'';
    }
}