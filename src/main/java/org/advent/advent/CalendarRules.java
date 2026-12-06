
package org.advent.advent;

import java.time.LocalDate;
import java.util.List;

public class CalendarRules {

   // Проверка в тестовом режиме
    public static boolean canOpenTestDay(int day, List<Integer> openedDays) {

        if (day < 1 || day > 31) {
            return false;
        }

        // Уже открытые дни можно открывать повторно
        if (openedDays.contains(day)) {
            return true;
        }

        // Находим максимальный открытый день
        int maxOpenedDay = 0;

        for (int openedDay : openedDays) {
            if (openedDay > maxOpenedDay) {
                maxOpenedDay = openedDay;
            }
        }

        // Разрешаем только следующий день
        return day == maxOpenedDay + 1;
    }

    // Проверка доступности дня в обычном режиме
    public static boolean canOpenRegularDay(int day, LocalDate today) {

        if (day < 1 || day > 31) {
            return false;
        }

        // Обычный календарь работает только в декабре
        if (today.getMonthValue() != 12) {
            return false;
        }

        // Прошедшие дни и сегодняшний день доступны
        return day <= today.getDayOfMonth();
    }
}

