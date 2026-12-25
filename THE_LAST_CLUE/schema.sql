-- THE LAST CLUE schema (MySQL 8). The game runs this automatically at start-up, so you do not have to.
-- Running it by hand in MySQL Workbench also works.
CREATE DATABASE IF NOT EXISTS last_clue;
USE last_clue;

CREATE TABLE IF NOT EXISTS detectives (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS cases (
    id         INT PRIMARY KEY,
    title      VARCHAR(60) NOT NULL,
    story      TEXT NOT NULL,
    difficulty VARCHAR(10) NOT NULL,
    culprit    VARCHAR(40) NOT NULL
);

-- Suspects and witnesses. detail = alibi for a suspect, job title for a witness.
CREATE TABLE IF NOT EXISTS people (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    case_id     INT NOT NULL,
    person_type VARCHAR(10) NOT NULL,
    name        VARCHAR(40) NOT NULL,
    detail      VARCHAR(200) NOT NULL,
    FOREIGN KEY (case_id) REFERENCES cases(id)
);

CREATE TABLE IF NOT EXISTS answers (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    person_id INT NOT NULL,
    question  VARCHAR(200) NOT NULL,
    answer    TEXT NOT NULL,
    FOREIGN KEY (person_id) REFERENCES people(id)
);

CREATE TABLE IF NOT EXISTS evidence (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    case_id       INT NOT NULL,
    title         VARCHAR(60) NOT NULL,
    finding       TEXT NOT NULL,
    evidence_type VARCHAR(10) NOT NULL,
    FOREIGN KEY (case_id) REFERENCES cases(id)
);

CREATE TABLE IF NOT EXISTS results (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    detective_id INT NOT NULL,
    case_title   VARCHAR(60) NOT NULL,
    score        INT NOT NULL,
    solved       BOOLEAN NOT NULL,
    played_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (detective_id) REFERENCES detectives(id)
);
