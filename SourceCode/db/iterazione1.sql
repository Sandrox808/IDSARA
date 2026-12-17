-- =====================================================================
-- HackHub - Iterazione 1: modifiche allo schema
-- (Utente Registrato e Membro del Team)
--
-- Lo script NON viene eseguito dall'applicazione: va lanciato a mano,
-- per esempio con psql o dalla console database di IntelliJ.
-- È idempotente: si può rieseguire senza errori.
-- =====================================================================

BEGIN;

-- 1. Allinea la sequenza degli id di utente.
--    Gli utenti esistenti sono stati inseriti con id calcolati a mano (MAX + 1),
--    quindi la sequenza è rimasta a 1: il prossimo id generato andrebbe in conflitto.
--    Dopo questo comando il prossimo id sarà MAX(id) + 1.
SELECT setval(pg_get_serial_sequence('utente', 'id'),
              GREATEST(COALESCE((SELECT MAX(id) FROM utente), 0) + 1, 100000),
              false);

-- 2. Inviti a unirsi a un team.
CREATE TABLE IF NOT EXISTS invito (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_team         INTEGER     NOT NULL REFERENCES team (id),
    id_mittente     INTEGER     NOT NULL REFERENCES utente (id),
    id_destinatario INTEGER     NOT NULL REFERENCES utente (id),
    stato           VARCHAR(20) NOT NULL DEFAULT 'IN_ATTESA'
                    CHECK (stato IN ('IN_ATTESA', 'ACCETTATO', 'RIFIUTATO', 'ANNULLATO')),
    data_creazione  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK (id_mittente <> id_destinatario)
);

-- Al massimo un invito in attesa per la stessa coppia team/destinatario.
CREATE UNIQUE INDEX IF NOT EXISTS invito_in_attesa_unico
    ON invito (id_team, id_destinatario)
    WHERE stato = 'IN_ATTESA';

-- 3. Contenuto della sottomissione (link al repository o testo) e data dell'ultima modifica.
ALTER TABLE sottomissione ADD COLUMN IF NOT EXISTS contenuto TEXT;
ALTER TABLE sottomissione ADD COLUMN IF NOT EXISTS data_ultima_modifica TIMESTAMPTZ;

-- 4. Nome del team unico, senza distinzione tra maiuscole e minuscole.
CREATE UNIQUE INDEX IF NOT EXISTS team_nome_unico
    ON team (lower(nome_del_team));

COMMIT;
