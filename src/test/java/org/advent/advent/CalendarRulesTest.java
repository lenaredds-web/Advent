
package org.advent.advent;
//тесты: в тестовом режиме
//1. Первый день доступен
//2. Нельзя пропускать дни.
//3. Следующий день доступен для открытия после предыдущего.
//4. Ранее открытые дни можно открывать повторно.
//в обычном режиме:
//1. Доступна текущая дата, а будущие даты не доступны.
//2. Работает в декабре, в остальные месяцы нет, так как текущей даты нет на календаре.
//3. Проверка недопустимых номеров дней

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalendarRulesTest {

    // Тесты тестового режима

    @Test
    void firstDayIsAvailableWhenNoDaysOpened() {
        assertTrue(CalendarRules.canOpenTestDay(1, List.of()));
    }

    @Test
    void secondDayIsUnavailableWhenNoDaysOpened() {
        assertFalse(CalendarRules.canOpenTestDay(2, List.of()));
    }

    @Test
    void nextDayIsAvailableAfterPreviousDayOpened() {
        assertTrue(CalendarRules.canOpenTestDay(2, List.of(1)));
    }

    @Test
    void previouslyOpenedDayCanBeOpenedAgain() {
        assertTrue(CalendarRules.canOpenTestDay(1, List.of(1, 2)));
    }

    @Test
    void cannotSkipDays() {
        assertFalse(CalendarRules.canOpenTestDay(3, List.of(1)));
    }

    @Test
    void day32IsInvalidInTestMode() {
        assertFalse(CalendarRules.canOpenTestDay(32, List.of()));
    }

    // Тесты обычного режима

    @Test
    void previousDayIsAvailableInDecember() {
        LocalDate today = LocalDate.of(2026, 12, 6);

        assertTrue(CalendarRules.canOpenRegularDay(5, today));
    }

    @Test
    void currentDayIsAvailableInDecember() {
        LocalDate today = LocalDate.of(2026, 12, 6);

        assertTrue(CalendarRules.canOpenRegularDay(6, today));
    }

    @Test
    void futureDayIsUnavailableInDecember() {
        LocalDate today = LocalDate.of(2026, 12, 6);

        assertFalse(CalendarRules.canOpenRegularDay(7, today));
    }

    @Test
    void daysAreUnavailableOutsideDecember() {
        LocalDate today = LocalDate.of(2026, 11, 30);

        assertFalse(CalendarRules.canOpenRegularDay(1, today));
    }

    @Test
    void day32IsInvalidInRegularMode() {
        LocalDate today = LocalDate.of(2026, 12, 6);

        assertFalse(CalendarRules.canOpenRegularDay(32, today));
    }
}

