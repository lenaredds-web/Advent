package org.advent.advent;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DatabaseManager {
    private static final String DEFAULT_URL = "jdbc:sqlite:advent_calendar.db";

    private static String databaseUrl = DEFAULT_URL;
    static void
    setDatabaseUrlForTests(String url) {databaseUrl = url;
    }
static void resetDatabaseUrl() {
        databaseUrl = DEFAULT_URL;
}
    // 1. Подключение и создание таблиц
    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(databaseUrl);
             Statement stmt = conn.createStatement()) {

            // Таблица со всеми возможными подарками
            stmt.execute("CREATE TABLE IF NOT EXISTS Gifts (id INTEGER PRIMARY KEY, text TEXT)");
            // Таблица с календарем (какой подарок в какой день)
            stmt.execute("CREATE TABLE IF NOT EXISTS Calendar (day_id INTEGER PRIMARY KEY, gift_id INTEGER)");
            // Таблица прогресса ТОЛЬКО для тестового режима
            stmt.execute("CREATE TABLE IF NOT EXISTS TestProgress (day_id INTEGER PRIMARY KEY, CHECK (day_id BETWEEN 1 AND 31))");

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Gifts");
            if (rs.next() && rs.getInt(1) == 0) {
                String[] myGifts = {
                        "Съешь сегодня мандаринку!", "Посмотри новогодний фильм или мультик.",
                        "Напиши список желаний на следующий год.", "Сделай фото снежинки или зимнего пейзажа.",
                        "Позвони бабушке или дедушке и пожелай им счастья.", "Выпей чашку горячего какао с маршмеллоу.",
                        "Нарисуй снеговика (на бумаге или в Paint).", "Устрой себе 15 минут тишины под новогоднюю музыку.",
                        "Сделай доброе дело (помоги родителям по дому).", "Попробуй поймать снежинку на ладошку (или на язык).",
                        "Собери пазл или поиграй в настольную игру.", "Съешь что-нибудь вкусное, что давно хотела.",
                        "Напиши 5 вещей, за которые ты благодарна этому году.", "Сделай зарядку под веселую музыку.",
                        "Проведи вечер без телефона (хотя бы час).", "Придумай новогоднее поздравление для друга.",
                        "Завари необычный чай.", "Надень сегодня что-то красное или зеленое.",
                        "Сделай себе маленький подарок.", "Улыбнись своему отражению в зеркале!",
                        "Сходи на прогулку (если погода позволяет).", "Прочитай несколько страниц книги.",
                        "Послушай свой любимый трек.", "Проверь, все ли готово к празднику.",
                        "Сделай массаж рук или лица.", "Попробуй нарисовать елочку одной линией.",
                        "Напиши комплимент кому-то из близких.", "Сделай генеральную уборку в одной из комнат.",
                        "Приготовь что-то по новому рецепту.", "Посмотри видео с милыми животными.",
                        "Купи или сделай маленький сувенир.", "Сделай растяжку или йогу.",
                        "Посчитай, сколько дней осталось до Нового года.", "Загадай желание, когда увидишь падающую звезду.",
                        "Просто отдохни и ничего не делай 10 минут!"
                };

                String insertSql = "INSERT INTO Gifts (text) VALUES (?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    for (String giftText : myGifts) {
                        pstmt.setString(1, giftText);
                        pstmt.executeUpdate();
                    }
                }
            }

            rs = stmt.executeQuery("SELECT COUNT(*) FROM Calendar");
            if (rs.next() && rs.getInt(1) == 0) {
                generateNewCalendar(conn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2. Перемешивание заданий и привязка к 31 дню
    public static void generateNewCalendar(Connection conn) throws SQLException {
        List<Integer> allGiftIds = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id FROM Gifts")) {
            while (rs.next()) allGiftIds.add(rs.getInt("id"));
        }

        if (allGiftIds.size() < 31) {
            System.out.println("ОШИБКА: В базе меньше 31 задания!");
            return;
        }

        Collections.shuffle(allGiftIds);


        String sql = "INSERT OR REPLACE INTO Calendar (day_id, gift_id) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int day = 1; day <= 31; day++) {
                pstmt.setInt(1, day);
                pstmt.setInt(2, allGiftIds.get(day - 1));
                pstmt.executeUpdate();
            }
        }
    }

    // 3. Получить текст для конкретного дня
    public static String getGiftText(int day) {
        String sql = "SELECT Gifts.text FROM Gifts JOIN Calendar ON Gifts.id = Calendar.gift_id WHERE Calendar.day_id = ?";
        try (Connection conn = DriverManager.getConnection(databaseUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, day);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("text");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Задание не найдено!";
    }

       // 4. Сохранить открытый день в тестовом режиме
    public static void openDayInTestMode(int day) {
        String sql = "INSERT OR IGNORE INTO TestProgress (day_id) VALUES (?)";
        try (Connection conn = DriverManager.getConnection(databaseUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, day);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 5. Получить список открытых дней для тестового режима
    public static List<Integer> getTestOpenedDays() {
        List<Integer> openedDays = new ArrayList<>();
        String sql = "SELECT day_id FROM TestProgress";
        try (Connection conn = DriverManager.getConnection(databaseUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) openedDays.add(rs.getInt("day_id"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return openedDays;
    }

    // 6. Сброс тестового прогресса и перемешивание подарков
    public static void resetTestProgressAndShuffle() {
        try (Connection conn = DriverManager.getConnection(databaseUrl)) {

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM TestProgress");
            }

            generateNewCalendar(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}