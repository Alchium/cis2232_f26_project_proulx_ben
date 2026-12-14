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

# Initial sample data: 50 matches, oldest first
INSERT INTO MatchEntry
(playerName, currentRank, rankProgress, eliminations, placement, win, matchDate, matchTime)
VALUES
    ('Player5', 'Bronze I', 8, 4, 44, false, '2026-08-03', '14:14:17'),
    ('Player2', 'Silver II', 70, 8, 1, true, '2026-08-03', '18:41:24'),
    ('Player3', 'Platinum III', 89, 12, 1, true, '2026-08-05', '18:28:15'),
    ('Player4', 'Champion I', 47, 3, 4, false, '2026-08-06', '16:57:00'),
    ('Player4', 'Champion I', 68, 7, 5, false, '2026-08-08', '17:42:59'),
    ('Player5', 'Bronze I', 0, 2, 72, false, '2026-08-10', '14:25:54'),
    ('Player2', 'Silver III', 5, 13, 1, true, '2026-08-16', '21:19:56'),
    ('Player3', 'Diamond I', 4, 7, 9, false, '2026-08-18', '21:08:05'),
    ('Player3', 'Platinum III', 93, 1, 76, false, '2026-08-19', '23:33:37'),
    ('Player5', 'Bronze I', 20, 6, 2, false, '2026-08-20', '18:08:28'),
    ('Player4', 'Champion I', 85, 3, 5, false, '2026-08-23', '16:12:40'),
    ('Player1', 'Gold I', 10, 2, 74, false, '2026-08-25', '14:05:34'),
    ('Player2', 'Silver III', 19, 6, 6, false, '2026-08-26', '13:02:09'),
    ('Player4', 'Champion II', 7, 8, 4, false, '2026-08-29', '21:58:20'),
    ('Player3', 'Diamond I', 23, 8, 1, true, '2026-09-02', '23:19:02'),
    ('Player2', 'Silver III', 39, 6, 3, false, '2026-09-03', '17:53:18'),
    ('Player2', 'Silver III', 37, 4, 40, false, '2026-09-15', '22:15:00'),
    ('Player5', 'Bronze I', 10, 2, 66, false, '2026-09-15', '22:56:32'),
    ('Player1', 'Gold I', 36, 4, 1, true, '2026-09-17', '23:39:41'),
    ('Player1', 'Gold I', 55, 5, 2, false, '2026-09-18', '12:12:56'),
    ('Player2', 'Silver III', 65, 6, 1, true, '2026-09-18', '19:53:36'),
    ('Player5', 'Bronze I', 0, 1, 61, false, '2026-09-20', '15:06:46'),
    ('Player5', 'Bronze I', 0, 0, 91, false, '2026-09-21', '13:19:34'),
    ('Player3', 'Diamond I', 49, 4, 1, true, '2026-09-22', '17:08:04'),
    ('Player3', 'Diamond I', 82, 11, 1, true, '2026-09-24', '23:47:45'),
    ('Player4', 'Champion I', 96, 1, 53, false, '2026-09-28', '12:45:04'),
    ('Player3', 'Diamond I', 98, 2, 2, false, '2026-09-28', '13:55:54'),
    ('Player5', 'Bronze I', 30, 8, 1, true, '2026-10-05', '17:32:05'),
    ('Player3', 'Diamond II', 14, 2, 2, false, '2026-10-08', '21:42:24'),
    ('Player3', 'Diamond II', 4, 2, 93, false, '2026-10-11', '22:07:16'),
    ('Player1', 'Gold I', 54, 5, 42, false, '2026-10-17', '21:53:12'),
    ('Player4', 'Champion II', 10, 6, 8, false, '2026-10-19', '19:17:59'),
    ('Player5', 'Bronze I', 46, 2, 3, false, '2026-11-03', '19:58:01'),
    ('Player1', 'Gold I', 66, 4, 10, false, '2026-11-23', '13:29:41'),
    ('Player2', 'Silver III', 55, 2, 56, false, '2026-11-23', '16:58:14'),
    ('Player1', 'Gold I', 68, 0, 15, false, '2026-11-24', '17:48:14'),
    ('Player1', 'Gold I', 84, 2, 3, false, '2026-11-28', '18:06:54'),
    ('Player2', 'Silver III', 49, 0, 41, false, '2026-11-28', '22:35:12'),
    ('Player5', 'Bronze I', 44, 4, 41, false, '2026-11-29', '14:34:21'),
    ('Player1', 'Gold I', 73, 1, 91, false, '2026-11-30', '15:13:59'),
    ('Player5', 'Bronze I', 43, 5, 42, false, '2026-11-30', '23:33:53'),
    ('Player3', 'Diamond II', 20, 8, 10, false, '2026-12-01', '21:29:28'),
    ('Player4', 'Champion II', 4, 0, 31, false, '2026-12-02', '19:43:20'),
    ('Player4', 'Champion II', 39, 13, 1, true, '2026-12-03', '16:55:38'),
    ('Player2', 'Silver III', 81, 10, 1, true, '2026-12-03', '18:03:06'),
    ('Player4', 'Champion II', 61, 8, 5, false, '2026-12-06', '12:41:08'),
    ('Player2', 'Silver III', 69, 0, 79, false, '2026-12-09', '16:26:52'),
    ('Player1', 'Gold I', 69, 2, 32, false, '2026-12-09', '18:04:36'),
    ('Player4', 'Champion II', 88, 5, 1, true, '2026-12-10', '16:15:49'),
    ('Player1', 'Gold I', 76, 5, 19, false, '2026-12-10', '17:00:26')
;

DROP TABLE IF EXISTS SkillsAssessmentSquashTechnical;
