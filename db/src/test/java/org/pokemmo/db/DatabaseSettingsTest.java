package org.pokemmo.db;

import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseSettingsTest {
  @Test
  void defaultsToTheLocalComposeDatabase() {
    Database.ConnectionSettings settings = Database.settingsFrom(Map.of());

    assertEquals("jdbc:postgresql://127.0.0.1:5432/mmo_db", settings.url());
    assertEquals("openmmo", settings.user());
    assertEquals("12345678", settings.password());
  }

  @Test
  void environmentOverridesKeepOnlineDatabaseConfigurationAvailable() {
    Database.ConnectionSettings settings = Database.settingsFrom(Map.of(
        "OPENMMO_DB_URL", "jdbc:postgresql://db.example.invalid:5432/online",
        "OPENMMO_DB_USER", "online-user",
        "OPENMMO_DB_PASSWORD", "configured-outside-the-repository"
    ));

    assertEquals("jdbc:postgresql://db.example.invalid:5432/online", settings.url());
    assertEquals("online-user", settings.user());
    assertEquals("configured-outside-the-repository", settings.password());
  }
}
