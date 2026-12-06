
package org.advent.advent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        String testUrl = "jdbc:sqlite:" +
                tempDir.resolve("advent-test.db").toAbsolutePath();

        DatabaseManager.setDatabaseUrlForTests(testUrl);
        DatabaseManager.initializeDatabase();
    }

    @AfterEach
    void tearDown() {
        DatabaseManager.resetDatabaseUrl();
    }

    @Test
    void openedDaysAreSavedAndLoadedFromDatabase() {
        DatabaseManager.openDayInTestMode(1);
        DatabaseManager.openDayInTestMode(2);

        List<Integer> openedDays =
                DatabaseManager.getTestOpenedDays();

        assertEquals(2, openedDays.size());
        assertTrue(openedDays.contains(1));
        assertTrue(openedDays.contains(2));
    }

    @Test
    void sameDayIsNotSavedTwice() {
        DatabaseManager.openDayInTestMode(1);
        DatabaseManager.openDayInTestMode(1);

        List<Integer> openedDays =
                DatabaseManager.getTestOpenedDays();

        assertEquals(1, openedDays.size());
        assertTrue(openedDays.contains(1));
    }

    @Test
    void resetClearsOpenedDays() {
        DatabaseManager.openDayInTestMode(1);
        DatabaseManager.openDayInTestMode(2);

        DatabaseManager.resetTestProgressAndShuffle();

        assertTrue(DatabaseManager.getTestOpenedDays().isEmpty());
    }

    @Test
    void giftTextCanBeLoadedFromDatabase() {
        String giftText = DatabaseManager.getGiftText(1);

        assertNotNull(giftText);
        assertFalse(giftText.isBlank());
        assertNotEquals("Задание не найдено!", giftText);
    }
}

