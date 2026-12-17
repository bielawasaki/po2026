package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.util.StringConverter;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.io.IOException;

public class SamochodController implements SamochodListener {
    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private Button startButton, stopButton, accelerateButton, decelerateButton;
    @FXML private Button gearUpButton, gearDownButton, pressClutchButton, releaseClutchButton;
    @FXML private Button addCarButton, deleteCarButton;
    @FXML private TextField modelTextField, registrationTextField, speedTextField;
    @FXML private TextField maxSpeedTextField, carStateTextField;
    @FXML private TextField engineNameTextField, enginePriceTextField, engineWeightTextField, rpmTextField;
    @FXML private TextField gearboxNameTextField, gearboxPriceTextField, gearboxWeightTextField, gearTextField;
    @FXML private TextField clutchNameTextField, clutchPriceTextField, clutchWeightTextField, clutchStateTextField;
    @FXML private TextField maxRpmTextField;
    @FXML private Pane mapPane, carIcon;

    private final ObservableList<Samochod> samochody = FXCollections.observableArrayList();
    private Samochod samochod;

    @FXML
    private void initialize() {
        samochody.add(new Samochod("Mercedes", "KR 12345", 300,
                new SkrzyniaBiegow("ZF", 10000, 50, "manualna", 6,
                        new Sprzeglo("Sachs", 700, 10)),
                new Silnik("V6", 5000, 150, 300, 6, 3.0f, 7000)));
        samochody.add(new Samochod("Fiat", "KR 67890", 180,
                new SkrzyniaBiegow("Fiat", 3000, 35, "manualna", 5,
                        new Sprzeglo("Valeo", 450, 8)),
                new Silnik("1.2", 2500, 90, 75, 4, 1.2f, 6000)));

        carComboBox.setConverter(new StringConverter<Samochod>() {
            @Override public String toString(Samochod car) {
                return car == null ? "" : car.getModel() + " (" + car.getNrRejestracyjny() + ")";
            }
            @Override public Samochod fromString(String text) { return null; }
        });
        carComboBox.setItems(samochody);

        carComboBox.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldCar, newCar) -> {
                ustawAktywny(newCar);
            });

        carComboBox.getSelectionModel().selectFirst();
    }

    @Override
    public void update() {
        if (Platform.isFxApplicationThread()) {
            refresh();
        } else {
            Platform.runLater(this::refresh);
        }
    }

    private void ustawAktywny(Samochod nowy) {
        if (samochod != null) {
            samochod.removeListener(this);
        }

        samochod = nowy;

        if (samochod != null) {
            samochod.addListener(this);
        }

        refresh();
    }

    private void refreshKomponent(Komponent komponent, TextField nazwa, TextField cena, TextField waga) {
        nazwa.setText(komponent.getNazwa());
        cena.setText(String.valueOf(komponent.getCena()));
        waga.setText(String.valueOf(komponent.getWaga()));
    }

    private void refresh() {
        boolean brak = samochod == null;
        for (Button button : new Button[]{startButton, stopButton, accelerateButton, decelerateButton,
                gearUpButton, gearDownButton, pressClutchButton, releaseClutchButton, deleteCarButton}) {
            button.setDisable(brak);
        }
        carIcon.setVisible(!brak);
        if (brak) {
            for (TextField field : new TextField[]{modelTextField, registrationTextField, speedTextField,
                    maxSpeedTextField, carStateTextField, engineNameTextField, enginePriceTextField,
                    engineWeightTextField, rpmTextField, maxRpmTextField, gearboxNameTextField, gearboxPriceTextField,
                    gearboxWeightTextField, gearTextField, clutchNameTextField, clutchPriceTextField,
                    clutchWeightTextField, clutchStateTextField}) {
                field.clear();
            }
            return;
        }

        synchronized (samochod) {
            Silnik silnik = samochod.getSilnik();
            SkrzyniaBiegow skrzynia = samochod.getSkrzyniaBiegow();
            modelTextField.setText(samochod.getModel());
            registrationTextField.setText(samochod.getNrRejestracyjny());
            maxSpeedTextField.setText(String.valueOf(samochod.getPredkoscMax()));
            maxRpmTextField.setText(String.valueOf(silnik.getMaxObroty()));
            carStateTextField.setText(silnik.isWlaczony() ? "Włączony" : "Wyłączony");
            refreshKomponent(silnik, engineNameTextField, enginePriceTextField, engineWeightTextField);
            rpmTextField.setText(String.valueOf(silnik.getObroty()));
            refreshKomponent(skrzynia, gearboxNameTextField, gearboxPriceTextField, gearboxWeightTextField);
            gearTextField.setText(String.valueOf(skrzynia.getAktualnyBieg()));
            refreshKomponent(skrzynia.getSprzeglo(), clutchNameTextField, clutchPriceTextField, clutchWeightTextField);
            clutchStateTextField.setText(skrzynia.getSprzeglo().getStanSprzegla() ? "Wciśnięte" : "Zwolnione");
            refreshPosition();
        }
    }

    @FXML
    private void onStartButton() {
        samochod.wlacz();
    }

    @FXML
    private void onStopButton() {
        samochod.wylacz();
    }

    @FXML
    private void onAccelerateButton() {
        samochod.dodajGazu();
    }

    @FXML
    private void onDecelerateButton() {
        samochod.ujmijGazu();
    }

    @FXML
    private void onPressClutchButton() {
        samochod.wcisnijSprzeglo();
    }

    @FXML
    private void onReleaseClutchButton() {
        samochod.puscSprzeglo();
    }

    @FXML
    private void onGearUpButton() {
        try {
            samochod.zwiekszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onGearDownButton() {
        try {
            samochod.zmniejszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }

    @FXML
    private void onDeleteCarButton() {
        if (samochod == null)
            return;

        samochod.interrupt();

        samochody.remove(samochod);

        if (samochody.isEmpty()) {
            carComboBox.getSelectionModel().clearSelection();
        } else {
            carComboBox.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void onMapClicked(MouseEvent event) {
        if (samochod == null)
            return;

        float x = (float) (event.getX() - carIcon.getWidth() / 2);
        float y = (float) (event.getY() - carIcon.getHeight() / 2);

        samochod.setCel(new Position(x, y));
    }

    private void refreshPosition() {
        if (samochod == null)
            return;

        Position position = samochod.getPosition();

        carIcon.setTranslateX(position.x);
        carIcon.setTranslateY(position.y);
        carIcon.setRotate(samochod.getKat());

        speedTextField.setText(
                String.format("%.2f", samochod.getPredkosc())
        );
    }

    @FXML
    private void onAddCarButton() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("dodaj-samochod-view.fxml")
            );

            Stage stage = new Stage();

            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Dodaj nowy samochód");

            DodajSamochodController controller = loader.getController();
            controller.setMainController(this);

            stage.initOwner(addCarButton.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setResizable(false);

            stage.show();

        } catch (IOException e) {
            pokazBlad("Nie udało się otworzyć okna: " + e.getMessage());
        }
    }

    public void dodajSamochod(Samochod nowy) {
        samochody.add(nowy);
        carComboBox.getSelectionModel().select(nowy);
    }

    public boolean czyRejestracjaIstnieje(String rejestracja) {
        for (Samochod car : samochody) {
            if (car.getNrRejestracyjny().equalsIgnoreCase(rejestracja)) {
                return true;
            }
        }

        return false;
    }
}
