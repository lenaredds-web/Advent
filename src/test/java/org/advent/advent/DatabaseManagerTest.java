
package org.advent.advent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;


import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @TempDir
    Path tempDir;
    private String testUrl;


    @BeforeEach
    void setUp() {
        testUrl = "jdbc:sqlite:" +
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

    @Test
    void calendarContains31DaysWithUniqueGifts() throws Exception {
        try (Connection connection = DriverManager.getConnection(testUrl);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT COUNT(*), COUNT(DISTINCT gift_id) FROM Calendar")) {

            assertTrue(resultSet.next());

            assertEquals(31, resultSet.getInt(1));
            assertEquals(31, resultSet.getInt(2));
        }
    }

    @Test
    void calendarStillContains31UniqueGiftsAfterReset() throws Exception {
        DatabaseManager.openDayInTestMode(1);
        DatabaseManager.resetTestProgressAndShuffle();

        assertTrue(DatabaseManager.getTestOpenedDays().isEmpty());

        try (Connection connection = DriverManager.getConnection(testUrl);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT COUNT(*), COUNT(DISTINCT gift_id) FROM Calendar")) {

            assertTrue(resultSet.next());

            assertEquals(31, resultSet.getInt(1));
            assertEquals(31, resultSet.getInt(2));
        }
    }


}

