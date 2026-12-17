package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class DodajSamochodController {

    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private TextField maxSpeedTextField;

    @FXML private ComboBox<RodzajSilnika> engineComboBox;
    @FXML private ComboBox<RodzajSkrzyni> gearboxComboBox;
    @FXML private ComboBox<RodzajSprzegla> clutchComboBox;

    @FXML private Button confirmButton;
    @FXML private Button cancelButton;

    private SamochodController mainController;

    @FXML
    private void initialize() {
        engineComboBox.getItems().addAll(RodzajSilnika.values());
        gearboxComboBox.getItems().addAll(RodzajSkrzyni.values());
        clutchComboBox.getItems().addAll(RodzajSprzegla.values());

        engineComboBox.getSelectionModel().selectFirst();
        gearboxComboBox.getSelectionModel().selectFirst();
        clutchComboBox.getSelectionModel().selectFirst();
    }

    public void setMainController(SamochodController controller) {
        this.mainController = controller;
    }

    @FXML
    private void onCancelButton() {
        zamknijOkno();
    }

    private void zamknijOkno() {
        Stage stage = (Stage) confirmButton.getScene().getWindow();
        stage.close();
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.initOwner(confirmButton.getScene().getWindow());
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);

        alert.showAndWait();
    }

    @FXML
    private void onConfirmButton() {
        String model = modelTextField.getText().trim();

        String rejestracja = registrationTextField
                .getText().trim().toUpperCase();

        if (model.isEmpty()) {
            pokazBlad("Podaj model samochodu.");
            return;
        }

        if (rejestracja.isEmpty()) {
            pokazBlad("Podaj numer rejestracyjny.");
            return;
        }

        if (mainController.czyRejestracjaIstnieje(rejestracja)) {
            pokazBlad("Samochód o takim numerze rejestracyjnym już istnieje.");
            return;
        }

        int predkoscMax;

        try {
            predkoscMax = Integer.parseInt(
                    maxSpeedTextField.getText().trim()
            );
        } catch (NumberFormatException e) {
            pokazBlad("Prędkość maksymalna musi być liczbą całkowitą.");
            return;
        }

        if (predkoscMax <= 0) {
            pokazBlad("Prędkość maksymalna musi być większa od zera.");
            return;
        }

        Silnik silnik = engineComboBox.getValue().utworz();

        Sprzeglo sprzeglo = clutchComboBox.getValue().utworz();

        SkrzyniaBiegow skrzynia = gearboxComboBox
                .getValue().utworz(sprzeglo);

        Samochod nowy = new Samochod(
                model,
                rejestracja,
                predkoscMax,
                skrzynia,
                silnik
        );

        mainController.dodajSamochod(nowy);

        zamknijOkno();
    }
}