package com.example.calculations.window;

import com.example.calculations.Database;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Divider {

    @FXML
    private TextField vinField;
    @FXML
    private TextField r1Field;
    @FXML
    private TextField r2Field;
    @FXML
    private Label resultLabel;
    @FXML
    private Canvas canvas;

    @FXML
    private void handleCalculate() {
        resultLabel.setText("");

        try {
            double vin = parseField(vinField, "Vin");
            double r1 = parseField(r1Field, "R1");
            double r2 = parseField(r2Field, "R2");

            if (r1 <= 0 || r2 <= 0)
                throw new IllegalArgumentException("Сопротивление не может быть нулевым или отрицательным.");

            double vout = vin * r2 / (r1 + r2);
            resultLabel.setText(String.format("Vout = %.4f В", vout));

            drawDivider(vin, r1, r2, vout);

            String inputData = String.format("Vin=%.2f, R1=%.2f, R2=%.2f", vin, r1, r2);
            Database.saveHistory("Делитель напряжения", inputData, String.format("Vout=%.4f В", vout));

        } catch (NumberFormatException e) {
            resultLabel.setText("Ошибка: введите корректные числа.");
        } catch (IllegalArgumentException e) {
            resultLabel.setText("Ошибка: " + e.getMessage());
        }
    }

    private double parseField(TextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) throw new NumberFormatException(name + " не заполнено");
        return Double.parseDouble(text);
    }

    private void drawDivider(double vin, double r1, double r2, double vout) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.setFont(new Font("Arial", 14));

        double startX = 50;
        double startY = 50;
        double spacing = 80;
        double resWidth = 80;
        double resHeight = 20;

        gc.strokeLine(startX, startY, startX, startY + spacing);

        // R1 горизонтально
        gc.strokeRect(startX, startY + spacing, resWidth, resHeight);
        gc.fillText("R1 = " + r1 + " Ω", startX + resWidth + 5, startY + spacing + resHeight / 1.5);

        // Провод к R2
        gc.strokeLine(startX + resWidth, startY + spacing + resHeight / 2, startX + resWidth + spacing, startY + spacing + resHeight / 2);

        // R2 вертикально
        gc.strokeRect(startX + resWidth + spacing, startY + spacing, resHeight, resWidth);
        gc.fillText("R2 = " + r2 + " Ω", startX + resWidth + spacing + resHeight + 5, startY + spacing + resWidth / 1.5);

        // Провод вниз к GND
        gc.strokeLine(startX + resWidth + spacing + resHeight / 2, startY + spacing + resWidth, startX + resWidth + spacing + resHeight / 2, startY + spacing + resWidth + 30);
        gc.fillText("GND", startX + resWidth + spacing + resHeight / 2 - 15, startY + spacing + resWidth + 50);

        // Входное напряжение
        gc.fillText("Vin = " + vin + " В", startX - 10, startY - 10);

        // Выходное напряжение
        gc.fillText("Vout = " + String.format("%.2f В", vout), startX + resWidth + spacing / 2 - 20, startY + spacing + resHeight / 2 - 10);
    }

    @FXML
    private void handleClear() {
        vinField.clear();
        r1Field.clear();
        r2Field.clear();
        resultLabel.setText("");
        canvas.getGraphicsContext2D().clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }
}
