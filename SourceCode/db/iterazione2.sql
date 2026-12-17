-- =====================================================================
-- HackHub - Iterazione 2: modifiche allo schema
-- (Membro dello Staff: Organizzatore, Giudice, Mentore; pattern Observer)
--
-- Lo script NON viene eseguito dall'applicazione: va lanciato a mano,
-- per esempio con psql o dalla console database di IntelliJ.
-- È idempotente: si può rieseguire senza errori.
-- Richiede che db/iterazione1.sql sia già stato eseguito.
-- =====================================================================

BEGIN;

-- 1. Organizzatore che ha creato e gestisce l'hackathon.
--    NOT NULL funziona perché la tabella hackathon è vuota: se contenesse righe,
--    il comando fallirebbe e bisognerebbe prima assegnare un organizzatore a ciascuna.
ALTER TABLE hackathon
    ADD COLUMN IF NOT EXISTS organizzatore INTEGER NOT NULL REFERENCES utente (id);

CREATE INDEX IF NOT EXISTS hackathon_organizzatore_idx ON hackathon (organizzatore);

-- 2. Giudizio scritto del giudice, che accompagna il voto.
--    Voto e giudizio si assegnano insieme: o ci sono entrambi o nessuno dei due.
ALTER TABLE sottomissione ADD COLUMN IF NOT EXISTS giudizio TEXT;

ALTER TABLE sottomissione DROP CONSTRAINT IF EXISTS sottomissione_valutazione_completa;
ALTER TABLE sottomissione
    ADD CONSTRAINT sottomissione_valutazione_completa
    CHECK ((voto IS NULL) = (giudizio IS NULL));

-- 3. Richieste di supporto aperte da un membro del team verso i mentori.
--    La coppia team/hackathon deve corrispondere a un'iscrizione esistente.
CREATE TABLE IF NOT EXISTS richiesta_supporto (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_team         INTEGER     NOT NULL,
    id_hackathon    INTEGER     NOT NULL,
    id_richiedente  INTEGER     NOT NULL REFERENCES utente (id),
    descrizione     TEXT        NOT NULL,
    stato           VARCHAR(20) NOT NULL DEFAULT 'APERTA'
                    CHECK (stato IN ('APERTA', 'GESTITA')),
    data_creazione  TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (id_team, id_hackathon) REFERENCES iscrizione (id_team, id_hackathon)
);

CREATE INDEX IF NOT EXISTS richiesta_supporto_hackathon_idx
    ON richiesta_supporto (id_hackathon, stato);

-- 4. Call proposte da un mentore in risposta a una richiesta di supporto.
--    Il link è quello restituito dal sistema esterno Calendar.
CREATE TABLE IF NOT EXISTS call_supporto (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_richiesta    INTEGER      NOT NULL REFERENCES richiesta_supporto (id),
    id_mentore      INTEGER      NOT NULL REFERENCES utente (id),
    data_ora        TIMESTAMPTZ  NOT NULL,
    link            VARCHAR(255),
    data_creazione  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- 5. Segnalazioni di violazioni inviate da un mentore all'organizzatore.
CREATE TABLE IF NOT EXISTS segnalazione (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_mentore      INTEGER     NOT NULL REFERENCES utente (id),
    id_team         INTEGER     NOT NULL,
    id_hackathon    INTEGER     NOT NULL,
    descrizione     TEXT        NOT NULL,
    stato           VARCHAR(20) NOT NULL DEFAULT 'APERTA'
                    CHECK (stato IN ('APERTA', 'GESTITA')),
    data_creazione  TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (id_team, id_hackathon) REFERENCES iscrizione (id_team, id_hackathon)
);

CREATE INDEX IF NOT EXISTS segnalazione_hackathon_idx
    ON segnalazione (id_hackathon, stato);

-- 6. Notifiche scritte dagli osservatori (pattern Observer).
--    La CLI non riceve messaggi in tempo reale: legge le notifiche salvate qui.
CREATE TABLE IF NOT EXISTS notifica (
    id               INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_destinatario  INTEGER     NOT NULL REFERENCES utente (id),
    id_hackathon     INTEGER     REFERENCES hackathon (id),
    messaggio        TEXT        NOT NULL,
    letta            BOOLEAN     NOT NULL DEFAULT false,
    data_creazione   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS notifica_destinatario_idx
    ON notifica (id_destinatario, letta);

-- 7. Account organizzatore di prova (classe 33), inserito a mano come deciso:
--    nessun caso d'uso crea organizzatori. Password in chiaro per scelta di progetto.
INSERT INTO utente (class, nome, nome_pubblico, mail, password)
VALUES (33, 'Organizzatore HackHub', 'Organizzatore', 'organizzatore@hackhub.it', 'organizzatore')
ON CONFLICT (mail) DO NOTHING;

COMMIT;
