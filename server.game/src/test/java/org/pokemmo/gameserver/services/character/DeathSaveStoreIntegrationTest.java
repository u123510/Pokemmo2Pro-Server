package org.pokemmo.gameserver.services.character;

import org.junit.jupiter.api.Test;
import org.pokemmo.db.Database;
import org.pokemmo.gameserver.game.character.DeathSavePoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class DeathSaveStoreIntegrationTest {
    @Test
    void checkpointSurvivesAStoreReadAfterWrite() {
        String url = System.getenv("OPENMMO_TEST_DB_URL");
        assumeTrue(isLocalPostgresUrl(url), "Set OPENMMO_TEST_DB_URL to a local test database to run this integration test");

        int accountId = Integer.parseInt(System.getenv().getOrDefault("OPENMMO_TEST_ACCOUNT_ID", "1"));
        long characterId = Long.parseLong(System.getenv().getOrDefault("OPENMMO_TEST_CHARACTER_ID", "1"));
        String user = System.getenv().getOrDefault("OPENMMO_TEST_DB_USER", "openmmo");
        String password = System.getenv().getOrDefault("OPENMMO_TEST_DB_PASSWORD", "12345678");

        try (Database database = new Database(url, user, password)) {
            DeathSaveStore store = new DeathSaveStore(database);
            int previousPointId = store.load(characterId, accountId);
            assumeTrue(previousPointId >= 200 && previousPointId <= 213,
                    "The local test database must use current Unova checkpoint IDs");
            int nextPointId = previousPointId == 213 ? 212 : 213;
            try {
                store.save(characterId, accountId, point(nextPointId));
                assertEquals(nextPointId, store.load(characterId, accountId));
            } finally {
                store.save(characterId, accountId, point(previousPointId));
            }
        }
    }

    private static boolean isLocalPostgresUrl(String url) {
        return url != null && url.matches(
                "jdbc:postgresql://(?:localhost|127\\.0\\.0\\.1|\\[::1\\])(?::\\d+)?/[^?]+(?:\\?.*)?");
    }

    private static DeathSavePoint point(int id) {
        return new DeathSavePoint(id, "UNOVA_TEST", "Unova_Map_200", "Unova_Map_200",
                (short) 0, (short) 0, (byte) 0, 0, 0);
    }
}
