package info.hccis.model.jpa;


import info.hccis.student.util.CisUtility;

public class MatchEntry {

    public MatchEntry() {

    }

    private Integer matchId;
    private String playerName;
    private String currentRank;
    private double rankProgress;
    private Integer eliminations;
    private Integer placement;
    private boolean win;
    private String matchDate;
    private String matchTime;

    public void getInformation() {

        playerName = CisUtility.getInputString("Enter player name: ");
        currentRank = CisUtility.getInputString("Enter current rank: ");
        rankProgress =  CisUtility.getInputDouble("Enter rank progress: ");

        eliminations = CisUtility.getInputInt("Enter match eliminations: ");
        placement = CisUtility.getInputInt("Enter match placement: ");

        win = CisUtility.getInputBoolean("Did the user win? (true/false): ");
        matchDate = CisUtility.getInputString("Enter match date: (YYYY-MM-DD) ");
        matchTime = CisUtility.getInputString("Enter match time: (HH:MM:SS) ");
    }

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
        this.playerName = playerName;
    }

    public String getCurrentRank() {
        return currentRank;
    }

    public void setCurrentRank(String currentRank) {
        this.currentRank = currentRank;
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

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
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

    public void display() {
        System.out.println(this.toString());
    }

    @Override
    public String toString() {
        return "\n========== FORTNITE MATCH ==========\n" +
                "Match ID:              " + matchId + "\n" +
                "Match Date:            " + matchDate + "\n" +
                "Match Time:            " + matchTime + "\n" +
                "---------------------------------\n" +
                "Player:                " + playerName + "\n" +
                "---------------------------------\n" +
                "Rank Stats:\n" +
                "  Current Rank:        " + currentRank + "\n" +
                "  Rank Progress:       " + rankProgress + "\n" +
                "---------------------------------\n" +
                "Match Stats:\n" +
                "  Eliminations:        " + eliminations + "\n" +
                "  Placement:           " + placement + "\n" +
                "  Win:                 " + win + "\n" +
                "=================================";
    }

}