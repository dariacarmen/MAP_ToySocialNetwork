-- Tabela pentru cererile de prietenie (laboratorul 7).
-- Se ruleaza in pgAdmin, in Query Tool, pe baza de date socialnetwork,
-- dupa sql/socialnetwork.sql (are nevoie de tabela users).
-- Poate fi rulat de mai multe ori.

-- id-ul il genereaza baza de date; cand un utilizator este sters, cererile
-- lui dispar automat (ON DELETE CASCADE)
CREATE TABLE IF NOT EXISTS friend_requests (
                                               id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                               from_id BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    to_id   BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    status  VARCHAR   NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    date    TIMESTAMP NOT NULL,
    CHECK (from_id <> to_id)
    );

SELECT * FROM friend_requests ORDER BY id;