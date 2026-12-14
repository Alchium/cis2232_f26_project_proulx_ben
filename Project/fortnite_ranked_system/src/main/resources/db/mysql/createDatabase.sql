# Initial S1 db setup

DROP DATABASE IF EXISTS cis2232_fortnite_ranked_system;
CREATE DATABASE cis2232_fortnite_ranked_system;
use cis2232_fortnite_ranked_system;

DROP TABLE IF EXISTS MatchEntry;
CREATE TABLE MatchEntry (
                            matchId           INT             NOT NULL AUTO_INCREMENT,
                            playerName        VARCHAR(100)    NOT NULL,
                            currentRank       VARCHAR(20)     NOT NULL,
                            rankProgress      DECIMAL(5,2)    NOT NULL,
                            eliminations      INT             NOT NULL,
                            placement         INT             NOT NULL,
                            win               BOOL            NOT NULL,
                            matchDate         VARCHAR(10)     NOT NULL,
                            matchTime         VARCHAR(10)     NOT NULL,
                            PRIMARY KEY (matchId)
);

INSERT INTO MatchEntry
(playerName, currentRank, rankProgress, eliminations, placement, win, matchDate, matchTime)

# Initial sample data
VALUES
    ('Player1', 'Silver I', 23,  25, 1, true, '2026-09-28','15:10:56'),
    ('Player1', 'Gold II', 99, 43, 1, true, '2026-09-23','15:10:56'),
    ('Player1', 'Bronze III', 0, 3, 93, false, '2026-08-10','15:10:56'),
    ('Player2', 'Bronze III', 23,  25, 1, true, '2026-09-28','15:10:56'),
    ('Player3', 'Gold I', 12, 4, 56, false, '2026-09-23','15:10:56'),
    ('Player2', 'Gold I', 0, 3, 87, false,  '2026-08-10','15:10:56'),
    ('Player1', 'Bronze I', 23,  25, 1, true, '2026-09-28','15:10:56'),
    ('Player3', 'Gold I', 16, 12, 3, false, '2026-09-23','15:10:56'),
    ('Player1', 'Gold I', 30, 9, 23, false,  '2026-08-10','15:10:56'),
    ('Player2', 'Bronze III', 23,  25, 1, true, '2026-09-28','15:10:56'),
    ('Player3', 'Gold III', 82, 14, 1, true, '2026-09-23','15:10:56'),
    ('Player2', 'Gold II', 1, 3, 1, true,  '2026-08-10','15:10:56')
;

DROP TABLE IF EXISTS SkillsAssessmentSquashTechnical;
