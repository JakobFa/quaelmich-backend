package io.github.jakobfa.webtechproject;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

/**
 * Prüft die Flyway-Skripte gegen ein echtes Postgres (die übrigen Tests laufen auf H2 ohne Flyway).
 * Schlägt fehl, wenn eine @Entity eine Spalte oder Tabelle bekommt, für die es noch keine Migration gibt.
 */
class MigrationTest {

	private static final EmbeddedPostgres POSTGRES = start();

	private static EmbeddedPostgres start() {
		try {
			return EmbeddedPostgres.builder().start();
		} catch (IOException e) {
			throw new IllegalStateException("Eingebettetes Postgres startet nicht", e);
		}
	}

	@AfterAll
	static void stop() throws IOException {
		POSTGRES.close();
	}

	private static DataSource newDatabase(String name) {
		new JdbcTemplate(POSTGRES.getPostgresDatabase()).execute("CREATE DATABASE " + name);
		return POSTGRES.getDatabase("postgres", name);
	}

	private static Flyway flyway(DataSource dataSource) {
		// dieselben Einstellungen wie in application.properties
		return Flyway.configure().dataSource(dataSource).baselineOnMigrate(true).baselineVersion("1").load();
	}

	/** Leere Datenbank (lokal, neue Umgebung): alle Migrationen laufen, danach passt das Schema zu den Entities. */
	@Nested
	@SpringBootTest(properties = { "spring.flyway.enabled=true", "spring.jpa.hibernate.ddl-auto=validate",
			"spring.flyway.baseline-on-migrate=true", "spring.flyway.baseline-version=1" })
	class LeereDatenbank {

		@DynamicPropertySource
		static void datasource(DynamicPropertyRegistry registry) {
			newDatabase("leer");
			registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "leer"));
			registry.add("spring.datasource.username", () -> "postgres");
			registry.add("spring.datasource.password", () -> "");
		}

		@Autowired
		JdbcTemplate jdbc;

		@Test
		void allesAngewendetUndHibernateZufrieden() {
			// Kontext ist gestartet, also hat ddl-auto=validate nichts gefunden
			List<String> versionen = jdbc.queryForList(
					"SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank", String.class);
			assertThat(versionen).startsWith("1", "2", "3");
		}

	}

	/** Bestehende Datenbank wie Produktion: Tabellen ohne Flyway-Historie, mit Altlasten aus ddl-auto=update. */
	@Test
	void bestehendeDatenbankWirdUebernommen() throws IOException {
		DataSource dataSource = newDatabase("bestehend");
		JdbcTemplate jdbc = new JdbcTemplate(dataSource);
		jdbc.execute(new ClassPathResource("db/migration/V1__baseline.sql").getContentAsString(StandardCharsets.UTF_8));
		// Altlasten, die SchemaUpdates früher beim Start behoben hat
		jdbc.execute("ALTER TABLE invitation ADD COLUMN created_by_id bigint NOT NULL");
		jdbc.execute("ALTER TABLE athlete ALTER COLUMN ftp SET NOT NULL");
		// veraltete Enum-Regel: ein Wert, den es inzwischen gibt, fehlt
		jdbc.execute("ALTER TABLE athlete DROP CONSTRAINT athlete_level_check");
		jdbc.execute("ALTER TABLE athlete ADD CONSTRAINT athlete_level_check CHECK (level IN ('BEGINNER', 'HOBBY'))");

		// Tabelle, die ddl-auto=update schon angelegt hat, bevor Flyway live ging (V3 muss das vertragen)
		jdbc.execute("""
				CREATE TABLE saved_route (distance_meters integer NOT NULL, elevation_gain_meters integer NOT NULL,
				created_at timestamp(6) with time zone, id bigint NOT NULL PRIMARY KEY,
				owner_id bigint NOT NULL REFERENCES app_user(id), name character varying(80) NOT NULL,
				surface character varying(255) CHECK (surface IN ('ROAD', 'GRAVEL')))""");
		jdbc.execute("CREATE SEQUENCE saved_route_seq START WITH 1 INCREMENT BY 50");

		flyway(dataSource).migrate();

		assertThat(jdbc.queryForList("SELECT version || ':' || type FROM flyway_schema_history ORDER BY installed_rank",
				String.class)).containsExactly("1:BASELINE", "2:SQL", "3:SQL");
		assertThat(nullable(jdbc, "invitation", "created_by_id")).isTrue();
		assertThat(nullable(jdbc, "athlete", "ftp")).isTrue();
		assertThat(jdbc.queryForObject("""
				SELECT count(*) FROM pg_constraint
				WHERE contype = 'c' AND conrelid <> 0 AND pg_get_constraintdef(oid) LIKE '%= ANY%'""", Integer.class)).isZero();
		// Bereichsregeln bleiben
		assertThat(jdbc.queryForObject("SELECT count(*) FROM pg_constraint WHERE conname = 'athlete_ftp_check'",
				Integer.class)).isOne();
	}

	private static boolean nullable(JdbcTemplate jdbc, String table, String column) {
		return "YES".equals(jdbc.queryForObject(
				"SELECT is_nullable FROM information_schema.columns WHERE table_name = ? AND column_name = ?",
				String.class, table, column));
	}

}
