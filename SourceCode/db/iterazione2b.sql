-- =====================================================================
-- HackHub - Iterazione 2b: modifiche allo schema
-- (Builder completo: premio in denaro, giudice obbligatorio, staff per un solo hackathon)
--
-- Lo script NON viene eseguito dall'applicazione: va lanciato a mano,
-- per esempio con psql o dalla console database di IntelliJ.
-- È idempotente: si può rieseguire senza errori.
-- Richiede che db/iterazione2.sql sia già stato eseguito.
-- =====================================================================

BEGIN;

-- 1. Premio in denaro: da testo libero a importo in euro con due decimali.
--    La conversione funziona perché la tabella hackathon è vuota; con righe già presenti
--    fallirebbe sui valori non numerici (per esempio "1000 euro").
ALTER TABLE hackathon
    ALTER COLUMN premio TYPE NUMERIC(10, 2) USING premio::NUMERIC(10, 2);
ALTER TABLE hackathon ALTER COLUMN premio SET NOT NULL;

ALTER TABLE hackathon DROP CONSTRAINT IF EXISTS hackathon_premio_positivo;
ALTER TABLE hackathon
    ADD CONSTRAINT hackathon_premio_positivo CHECK (premio > 0);

-- 2. Il Giudice si sceglie alla creazione: la colonna diventa obbligatoria.
ALTER TABLE hackathon ALTER COLUMN giudice SET NOT NULL;

-- 3. Ogni account dello staff è assegnato a un solo hackathon.
--    Un Giudice giudica un solo hackathon, un Mentore affianca un solo hackathon.
CREATE UNIQUE INDEX IF NOT EXISTS hackathon_giudice_unico ON hackathon (giudice);
CREATE UNIQUE INDEX IF NOT EXISTS moderatore_utente_unico ON moderatore (id_utente);

COMMIT;
