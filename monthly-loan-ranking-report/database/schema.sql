-- MySQL 8.0+ schema for the Monthly Loan Ranking Report.
-- If your existing SkillPilot database already has these tables, compare the
-- column names and adjust the query in LoanRankingRepository.java as needed.

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

CREATE TABLE IF NOT EXISTS member (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS `loan` (
    loan_id INT PRIMARY KEY AUTO_INCREMENT,
    member_id INT NOT NULL,
    loan_date DATE NOT NULL,
    CONSTRAINT fk_loan_member
        FOREIGN KEY (member_id) REFERENCES member(member_id)
);

CREATE INDEX idx_loan_date_member ON `loan` (loan_date, member_id);

-- Optional sample data for a quick test:
INSERT INTO member (member_id, name) VALUES
    (1, 'Aarav Sharma'),
    (2, 'Diya Patil'),
    (3, 'Kabir Joshi')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO `loan` (member_id, loan_date) VALUES
    (1, '2026-12-02'),
    (1, '2026-12-08'),
    (1, '2026-12-11'),
    (2, '2026-12-03'),
    (2, '2026-12-09'),
    (3, '2026-12-05');
