package com.example.calculations.window;

import com.example.calculations.Database;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.DecimalFormat;

public class Ohm {

    @FXML private ToggleGroup group;
    @FXML private RadioButton uRadio;
    @FXML private RadioButton iRadio;
    @FXML private RadioButton rRadio;

    @FXML private TextField voltageField;
    @FXML private TextField currentField;
    @FXML private TextField resistanceField;

    @FXML private Label resultLabel;
    @FXML private Label errorLabel;

    private final DecimalFormat df = new DecimalFormat("#.######");

    @FXML
    private void initialize() {
        errorLabel.setVisible(false);
        resultLabel.setText("");
        updateFieldsByMode();
    }

    @FXML
    private void onModeChanged() {
        updateFieldsByMode();
    }

    private void updateFieldsByMode() {
        boolean modeV = uRadio.isSelected();
        boolean modeI = iRadio.isSelected();
        boolean modeR = rRadio.isSelected();

        voltageField.setEditable(!modeV);
        currentField.setEditable(!modeI);
        resistanceField.setEditable(!modeR);

        voltageField.setPromptText(modeV ? "Будет рассчитано" : "Например: 12");
        currentField.setPromptText(modeI ? "Будет рассчитано" : "Например: 2");
        resistanceField.setPromptText(modeR ? "Будет рассчитано" : "Например: 6");

        errorLabel.setVisible(false);
        resultLabel.setText("");
    }

    @FXML
    private void handleCalculate() {
        errorLabel.setVisible(false);
        resultLabel.setText("");

        try {
            String inputData;
            if (uRadio.isSelected()) {
                double i = parseDoubleField(currentField, "Сила тока (I)");
                double r = parseDoubleField(resistanceField, "Сопротивление (R)");
                double v = i * r;
                resultLabel.setText("Напряжение: V = " + df.format(v) + " В");
                inputData = String.format("I=%.4f, R=%.4f", i, r);
                Database.saveHistory("Закон Ома", inputData, "V=" + df.format(v) + " В");
            } else if (iRadio.isSelected()) {
                double v = parseDoubleField(voltageField, "Напряжение (V)");
                double r = parseDoubleField(resistanceField, "Сопротивление (R)");
                if (r == 0.0) throw new IllegalArgumentException("Сопротивление не может быть нулём при вычислении тока.");
                double i = v / r;
                resultLabel.setText("Сила тока: I = " + df.format(i) + " А");
                inputData = String.format("V=%.4f, R=%.4f", v, r);
                Database.saveHistory("Закон Ома", inputData, "I=" + df.format(i) + " А");
            } else if (rRadio.isSelected()) {
                double v = parseDoubleField(voltageField, "Напряжение (V)");
                double i = parseDoubleField(currentField, "Сила тока (I)");
                if (i == 0.0) throw new IllegalArgumentException("Сила тока не может быть нулём при вычислении сопротивления.");
                double r = v / i;
                resultLabel.setText("Сопротивление: R = " + df.format(r) + " Ом");
                inputData = String.format("V=%.4f, I=%.4f", v, i);
                Database.saveHistory("Закон Ома", inputData, "R=" + df.format(r) + " Ом");
            }
        } catch (NumberFormatException nfe) {
            showError("Неверный формат числа. Используйте точку для десятичных дробей.");
        } catch (IllegalArgumentException iae) {
            showError(iae.getMessage());
        } catch (Exception e) {
            showError("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClear() {
        voltageField.clear();
        currentField.clear();
        resistanceField.clear();
        resultLabel.setText("");
        errorLabel.setVisible(false);
    }

    private double parseDoubleField(TextField field, String fieldName) {
        String text = field.getText().trim();
        if (text.isEmpty()) throw new IllegalArgumentException(fieldName + " не заполнено.");
        return Double.parseDouble(text);
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
