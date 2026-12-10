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
import javafx.animation.AnimationTimer;
import javafx.scene.input.MouseEvent;

public class SamochodController {
    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private Button startButton, stopButton, accelerateButton, decelerateButton;
    @FXML private Button gearUpButton, gearDownButton, pressClutchButton, releaseClutchButton;
    @FXML private Button addCarButton, deleteCarButton;
    @FXML private TextField modelTextField, registrationTextField, speedTextField;
    @FXML private TextField maxSpeedTextField, carStateTextField;
    @FXML private TextField engineNameTextField, enginePriceTextField, engineWeightTextField, rpmTextField;
    @FXML private TextField gearboxNameTextField, gearboxPriceTextField, gearboxWeightTextField, gearTextField;
    @FXML private TextField clutchNameTextField, clutchPriceTextField, clutchWeightTextField, clutchStateTextField;
    @FXML private Pane mapPane, carIcon;

    private AnimationTimer simulationTimer;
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
        carComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldCar, newCar) -> {
            samochod = newCar;
            refresh();
        });
        carComboBox.getSelectionModel().selectFirst();
        samochod = carComboBox.getSelectionModel().getSelectedItem();

        refresh();
        startSimulation();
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
                    engineWeightTextField, rpmTextField, gearboxNameTextField, gearboxPriceTextField,
                    gearboxWeightTextField, gearTextField, clutchNameTextField, clutchPriceTextField,
                    clutchWeightTextField, clutchStateTextField}) {
                field.clear();
            }
            return;
        }
        Silnik silnik = samochod.getSilnik();
        SkrzyniaBiegow skrzynia = samochod.getSkrzyniaBiegow();
        modelTextField.setText(samochod.getModel());
        registrationTextField.setText(samochod.getNrRejestracyjny());
//        speedTextField.clear(); // Model nie przechowuje aktualnej predkosci.
        maxSpeedTextField.setText(String.valueOf(samochod.getPredkoscMax()));
        carStateTextField.setText(silnik.isWlaczony() ? "Włączony" : "Wyłączony");
        refreshKomponent(silnik, engineNameTextField, enginePriceTextField, engineWeightTextField);
        rpmTextField.setText(String.valueOf(silnik.getObroty()));
        refreshKomponent(skrzynia, gearboxNameTextField, gearboxPriceTextField, gearboxWeightTextField);
        gearTextField.setText(String.valueOf(skrzynia.getAktualnyBieg()));
        refreshKomponent(skrzynia.getSprzeglo(), clutchNameTextField, clutchPriceTextField, clutchWeightTextField);
        clutchStateTextField.setText(skrzynia.getSprzeglo().getStanSprzegla() ? "Wciśnięte" : "Zwolnione");
//        Position position = samochod.getPosition();
//        carIcon.setTranslateX(position.x);
//        carIcon.setTranslateY(position.y);
        refreshPosition();
    }

    @FXML private void onStartButton() {
        samochod.getSilnik().uruchom();
        refresh();
    }
    @FXML private void onStopButton() {
        samochod.getSilnik().zatrzymaj();
        refresh();
    }
    @FXML private void onAccelerateButton() {
        samochod.getSilnik().zwiekszObroty();
        refresh();
    }
    @FXML private void onDecelerateButton() {
        samochod.getSilnik().zmniejszObroty();
        refresh();
    }
    @FXML private void onPressClutchButton() {
        samochod.getSkrzyniaBiegow().wcisnijSprzeglo();
        refresh();
    }
    @FXML private void onReleaseClutchButton() {
        samochod.getSkrzyniaBiegow().puscSprzeglo();
        refresh();
    }
    @FXML private void onGearUpButton() { zmienBieg(1); }
    @FXML private void onGearDownButton() { zmienBieg(-1); }

    private void zmienBieg(int zmiana) {
        SkrzyniaBiegow skrzynia = samochod.getSkrzyniaBiegow();
        try {
            skrzynia.zmienBieg(skrzynia.getAktualnyBieg() + zmiana);
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
        refresh();
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }

    @FXML private void onDeleteCarButton() {
        if (samochod == null) return;
        samochody.remove(samochod);
        if (samochody.isEmpty()) {
            carComboBox.getSelectionModel().clearSelection();
        } else {
            carComboBox.getSelectionModel().selectFirst();
        }
        samochod = carComboBox.getSelectionModel().getSelectedItem();
        refresh();
    }

    @FXML
    private void onMapClicked(MouseEvent event) {
        if (samochod == null)
            return;

        float x = (float) (event.getX() - carIcon.getWidth() / 2);
        float y = (float) (event.getY() - carIcon.getHeight() / 2);

        samochod.setCel(new Position(x, y));

        refresh();
    }

    private void startSimulation() {
        simulationTimer = new AnimationTimer() {
            private long lastTime = 0;

            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }

                float dt = (now - lastTime) / 1_000_000_000f;
                lastTime = now;

                dt = Math.min(dt, 0.1f);

                for (Samochod car : samochody) {
                    car.aktualizuj(dt);
                }

                if (samochod != null) {
                    refreshPosition();
                }
            }
        };

        simulationTimer.start();
    }

    private void refreshPosition() {
        if (samochod == null)
            return;

        Position position = samochod.getPosition();
        Position cel = samochod.getCel();

        float dx = cel.x - position.x;
        float dy = cel.y - position.y;

        if (dx != 0 || dy != 0) {
            double angle = Math.toDegrees(Math.atan2(dy, dx));
            carIcon.setRotate(angle);
        }

        carIcon.setTranslateX(position.x);
        carIcon.setTranslateY(position.y);

        speedTextField.setText(
                String.format("%.2f", samochod.getPredkosc())
        );
    }
}
