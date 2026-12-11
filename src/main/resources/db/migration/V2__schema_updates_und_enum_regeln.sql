-- 1) Was bisher config/SchemaUpdates.java bei jedem Start gemacht hat. In einer Datenbank, in der das
--    schon passiert ist (oder die mit V1 neu angelegt wurde), ändern diese Befehle nichts.

-- FTP ist seit dem Puls-Modus optional (Training ohne Wattmesser)
ALTER TABLE athlete ALTER COLUMN ftp DROP NOT NULL;
-- Einladungen erstellt nur noch der Betreiber (scripts/invite.sh), nicht mehr einzelne Nutzer.
-- Die Spalte gibt es nur noch in älteren Datenbanken (das Entity kennt sie nicht mehr), daher nur, wenn vorhanden.
DO $$
BEGIN
	IF EXISTS (SELECT 1 FROM information_schema.columns
	           WHERE table_schema = current_schema() AND table_name = 'invitation' AND column_name = 'created_by_id') THEN
		ALTER TABLE invitation ALTER COLUMN created_by_id DROP NOT NULL;
	END IF;
END $$;
-- Ziele ohne Event (FTP, Ausdauer …): dann hat das Profil kein Event
ALTER TABLE athlete ALTER COLUMN event_id DROP NOT NULL;
-- Die KI schreibt nur noch einen kurzen Text zur Form; die Werte rechnet quaelmich selbst
ALTER TABLE ai_assessment ALTER COLUMN status DROP NOT NULL;

-- 2) Hibernate hat für jede Enum-Spalte eine CHECK-Regel mit den damals erlaubten Werten angelegt
--    (z. B. athlete_level_check). ddl-auto=update hat diese Regeln nie nachgezogen, wenn ein Enum einen
--    neuen Wert bekam; in älteren Datenbanken können sie also veraltet sein. Ab jetzt müsste jeder neue
--    Enum-Wert eine eigene Migration bekommen, die leicht vergessen wird und dann erst beim Speichern
--    in Produktion auffällt. Die Werte prüft Java ohnehin (nur Enum-Werte lassen sich speichern),
--    deshalb fallen diese Listen-Regeln weg. Bereichsregeln wie ftp zwischen 50 und 600 bleiben.
DO $$
DECLARE
	r record;
BEGIN
	FOR r IN
		SELECT c.conrelid::regclass AS tabelle, c.conname AS regel
		FROM pg_constraint c
		JOIN pg_namespace n ON n.oid = c.connamespace
		WHERE c.contype = 'c'
		  AND n.nspname = current_schema()
		  AND pg_get_constraintdef(c.oid) LIKE '%= ANY (%ARRAY[%'
	LOOP
		EXECUTE format('ALTER TABLE %s DROP CONSTRAINT %I', r.tabelle, r.regel);
	END LOOP;
END $$;
