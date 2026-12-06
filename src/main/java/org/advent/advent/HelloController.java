package org.advent.advent;

import javafx.animation.RotateTransition;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;


public class HelloController {


    @FXML private GridPane calendarGrid;
    @FXML private CheckBox devModeCheckBox;
    @FXML private Button resetBtn;
    @FXML private Label statusLabel;
    @FXML private BorderPane rootPane;

    private Node calendarView;
    private Node calendarTop;
    private Node calendarBottom;


    private boolean isDevMode = false;

    // Список открытых дней загружается из БД только для тестового режима, для обычного берется текущая дата
    private List<Integer> testOpenedDays = new ArrayList<>();


    private int maxOpenedDay = 0;


    @FXML
    public void initialize() {
        calendarTop = rootPane.getTop();
        calendarView = rootPane.getCenter();
        calendarBottom = rootPane.getBottom();


        Task<List<Integer>> initTask = new Task<List<Integer>>() {
            @Override
            protected List<Integer> call() {

                DatabaseManager.initializeDatabase();
                return DatabaseManager.getTestOpenedDays();
            }
        };


        initTask.setOnSucceeded(event -> {
            testOpenedDays = initTask.getValue();
            maxOpenedDay = 0;


            for (int day : testOpenedDays) {
                if (day > maxOpenedDay) maxOpenedDay = day;
            }

            drawCalendar();
            updateResetButtonVisibility();
        });


        initTask.setOnFailed(event -> {
            Throwable error = initTask.getException();
            statusLabel.setText("Ошибка загрузки БД: " + error.getMessage());
        });


        Thread thread = new Thread(initTask);
        thread.setDaemon(true);
        thread.start();
    }


    @FXML
    public void toggleDevMode() {
        isDevMode = devModeCheckBox.isSelected(); // Узнаем, включили галочку или выключили


        maxOpenedDay = 0;
        if (isDevMode) {
            for (int day : testOpenedDays) {
                if (day > maxOpenedDay) maxOpenedDay = day;
            }
        }

        drawCalendar();
        updateResetButtonVisibility();
    }



    private void drawCalendar() {
        calendarGrid.getChildren().clear();

        for (int day = 1; day <= 31; day++) {

            Button dayBtn = new Button();
            dayBtn.setPrefSize(78, 78);
            dayBtn.setMinSize(68, 68);

            dayBtn.setAlignment(javafx.geometry.Pos.CENTER);
            dayBtn.setContentDisplay(
                    javafx.scene.control.ContentDisplay.GRAPHIC_ONLY
            );

            VBox vbox = new VBox();
            vbox.setAlignment(javafx.geometry.Pos.CENTER);
            vbox.setSpacing(3);

            Label dayLabel = new Label(String.valueOf(day));
            dayLabel.getStyleClass().add("day-number");

            Label monthLabel = new Label("декабря");
            monthLabel.getStyleClass().add("day-month");

            boolean isOpen = canOpenDay(day);
            boolean isOpened = isDevMode && testOpenedDays.contains(day);

            dayBtn.getStyleClass().add("day-button");

            if (isOpened) {
                dayBtn.getStyleClass().add("day-button-opened");
            } else if (isOpen) {
                dayBtn.getStyleClass().add("day-button-available");
            } else {
                dayBtn.getStyleClass().add("day-button-locked");
            }

            vbox.getChildren().addAll(dayLabel, monthLabel);
            dayBtn.setGraphic(vbox);

            final int currentDay = day;

            dayBtn.setOnAction(e ->
                    handleDayClick(currentDay, dayBtn)
            );

            int row = (day - 1) / 7;
            int col = (day - 1) % 7;

            calendarGrid.add(dayBtn, col, row);
        }
    }




    private boolean canOpenDay(int day) {
        if (isDevMode) {
           return CalendarRules.canOpenTestDay(day,testOpenedDays);

        } else {

            return CalendarRules.canOpenRegularDay(day, LocalDate.now());
        }
    }

      private void handleDayClick(int day, Button dayBtn) {

        if (!canOpenDay(day)) {
            showTooEarlyWarning();
            return;
        }

        RotateTransition rt = new RotateTransition(Duration.millis(500), dayBtn);
        rt.setByAngle(360);
        rt.play();


        if (isDevMode) {
            if (!testOpenedDays.contains(day)) {
                testOpenedDays.add(day);
                if (day > maxOpenedDay) maxOpenedDay = day;


                Task<Void> saveTask = new Task<Void>() {
                    @Override
                    protected Void call() {
                        DatabaseManager.openDayInTestMode(day);
                        return null;
                    }
                };
                new Thread(saveTask).start();
            }
        }


        String gift = DatabaseManager.getGiftText(day);


        LocalDate today = LocalDate.now();
        LocalDate nextNewYear = LocalDate.of(today.getYear() + 1, 1, 1);


        long daysLeft = ChronoUnit.DAYS.between(today, nextNewYear);


        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("d MMMM", new java.util.Locale("ru"));
        String prettyDate = today.format(formatter);


        String dayWord;
        long lastDigit = daysLeft % 10;
        long lastTwoDigits = daysLeft % 100;

        if (lastDigit == 1 && lastTwoDigits != 11) {
            dayWord = "день";
        } else if (lastDigit >= 2 && lastDigit <= 4 && (lastTwoDigits < 12 || lastTwoDigits > 14)) {
            dayWord = "дня";
        } else {
            dayWord = "дней";
        }


        String countdownText = "\n\nСегодня " + prettyDate + " 🎄 До Нового года осталось: " + daysLeft + " " + dayWord + ".";

        showGiftScreen(day,gift,countdownText);


    }
    private void showTooEarlyWarning() {

        javafx.stage.Stage stage = new javafx.stage.Stage();
        stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        stage.initStyle(javafx.stage.StageStyle.TRANSPARENT);


        VBox root = new VBox(15);
        root.setAlignment(javafx.geometry.Pos.CENTER);
        root.setPadding(new javafx.geometry.Insets(30));


        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #ffffff, #e6f2ff); " +
                "-fx-background-radius: 20px; " +
                "-fx-border-color: #87CEEB; " +
                "-fx-border-width: 3px; " +
                "-fx-border-radius: 20px; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 15, 0, 0, 5);");

        Label icon = new Label("⛄");
        icon.setStyle("-fx-font-size: 70px;");

        Label title = new Label("Рано открывать этот день!");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label text = new Label("Тишь тишь тишь, потерпи до завтра.\nНа сегодня уже было задание!");
        text.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d; -fx-text-alignment: center;");
        text.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Button closeBtn = new Button("Хорошо, я подожду");
        closeBtn.setStyle("-fx-background-color: #87CEEB; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10px 25px; -fx-background-radius: 10px; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> stage.close());


        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-background-color: #5DADE2; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10px 25px; -fx-background-radius: 10px; -fx-cursor: hand;"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-background-color: #87CEEB; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10px 25px; -fx-background-radius: 10px; -fx-cursor: hand;"));

        root.getChildren().addAll(icon, title, text, closeBtn);

        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT); // Делаем фон окна прозрачным
        stage.setScene(scene);


        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        stage.showAndWait();
    }

    private void showGiftScreen(int day, String gift, String countdownText) {
       Label decoration = new Label("❄   ✦   ❄");
       decoration.getStyleClass().add("task-decoration");

        Label title = new Label("День " + day);
        title.getStyleClass().add("task-title");

        Label subtitle = new Label("Новое задание адвент-календаря");
        subtitle.getStyleClass().add("task-subtitle");

        Label giftText = new Label(gift);
        giftText.setWrapText(true);
        giftText.setMaxWidth(500);
        giftText.getStyleClass().add("task-text");

        Label countdown = new Label(countdownText);
        countdown.getStyleClass().add("task-countdown");

        Button backButton = new Button("← Назад к календарю");
        backButton.getStyleClass().add("task-back-button");
        backButton.setOnAction(event -> showCalendarScreen());

        VBox taskScreen = new VBox(20);
        taskScreen.setAlignment(javafx.geometry.Pos.CENTER);
        taskScreen.setPadding(new javafx.geometry.Insets(30));
        taskScreen.getStyleClass().add("task-screen");

        taskScreen.getChildren().addAll(
                decoration,
                title,
                subtitle,
                giftText,
                countdown,
                backButton
        );

        rootPane.setTop(null);
        rootPane.setBottom(null);
        rootPane.setCenter(taskScreen);
    }

    private void showCalendarScreen() {
        rootPane.setTop(calendarTop);
        rootPane.setCenter(calendarView);
        rootPane.setBottom(calendarBottom);

        drawCalendar();
        updateResetButtonVisibility();
    }

    // Кнопка начать заново скрыта до момента первого открытого дня в тестовом режиме
    private void updateResetButtonVisibility() {
        if (resetBtn == null) return;


        boolean show = isDevMode && !testOpenedDays.isEmpty();

        resetBtn.setVisible(show);
        resetBtn.setManaged(show);
    }


    @FXML
    public void handleReset() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Вы уверены? Тестовый прогресс сбросится, а задания перемешаются.", ButtonType.YES, ButtonType.NO);

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                // Запускаем сброс в БД в фоновом потоке
                Task<Void> resetTask = new Task<Void>() {
                    @Override
                    protected Void call() {
                        DatabaseManager.resetTestProgressAndShuffle();
                        return null;
                    }
                };


                resetTask.setOnSucceeded(e -> {
                    testOpenedDays.clear();
                    maxOpenedDay = 0;

                    drawCalendar();
                    updateResetButtonVisibility();
                    statusLabel.setText("Игра начата заново! Задания перемешаны.");
                });

                new Thread(resetTask).start();
            }
        });
    }
}