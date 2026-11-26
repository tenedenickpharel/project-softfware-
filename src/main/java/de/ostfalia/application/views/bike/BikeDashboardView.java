
package de.ostfalia.application.views.bike;
import de.ostfalia.application.views.BasicLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import de.ostfalia.application.bike.Bike;
import de.ostfalia.application.bike.BikeFactory;
import de.ostfalia.application.bike.BikeRideSession;
import de.ostfalia.application.influx.BikeService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Route(value = "SE/BikeDashboard", layout = BasicLayout.class)
@PageTitle("Bike-Dashboard")
public class BikeDashboardView extends VerticalLayout {

    private final BikeService bikeService;

    private final BikePanel bike1 =
            new BikePanel("Fahrrad 1");

    private final BikePanel bike2 =
            new BikePanel("Fahrrad 2");

    // Zeit-Geschwindigkeitsdiagramm
    private final SpeedChart speedChart =
            new SpeedChart();

    private BikeRideSession ride1;
    private BikeRideSession ride2;

    private final Checkbox secondBike =
            new Checkbox("Zweites Fahrrad aktivieren");

    private final Button startButton =
            new Button("Fahrt starten");

    private final Button updateButton =
            new Button("Update");

    private final Button stopButton =
            new Button("Stop");

    public BikeDashboardView(BikeService bikeService) {

        this.bikeService = bikeService;

        setWidthFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background-color", "#f5f6f8")
                .set("min-height", "100vh");

        H2 title = new H2("Bike-Dashboard");

        Span subtitle = new Span(
                "Serie 2 - Zwei Fahrräder");

        subtitle.getStyle()
                .set("color", "#607080");

        // =====================================
        // KONFIGURATION BEIDER FAHRRÄDER
        // =====================================

        HorizontalLayout configurations =
                twoColumns(
                        bike1.configuration,
                        bike2.configuration);

        // =====================================
        // GEMEINSAMES DASHBOARD
        // =====================================

        HorizontalLayout dashboards =
                twoColumns(
                        bike1.dashboard,
                        bike2.dashboard);

        bike2.configuration.setVisible(false);
        bike2.dashboard.setVisible(false);

        secondBike.addValueChangeListener(event -> {

            boolean enabled =
                    Boolean.TRUE.equals(event.getValue());

            bike2.configuration.setVisible(enabled);
            bike2.dashboard.setVisible(enabled);
        });

        // =====================================
        // GEMEINSAME BUTTONS
        // =====================================

        startButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        updateButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        updateButton.setEnabled(false);
        stopButton.setEnabled(false);

        startButton.addClickListener(event ->
                startRides());

        updateButton.addClickListener(event ->
                updateRides());

        stopButton.addClickListener(event ->
                stopRides());

        HorizontalLayout buttons =
                new HorizontalLayout(
                        startButton,
                        updateButton,
                        stopButton);

        // =====================================
        // GESAMTES LAYOUT
        // =====================================

        add(
                title,
                subtitle,
                secondBike,
                new H3("Fahrräder konfigurieren"),
                configurations,
                new H3("Gemeinsames Dashboard"),
                dashboards,
                speedChart,
                buttons
        );
    }

    // =====================================
    // FAHRTEN STARTEN
    // =====================================

    private void startRides() {

        try {

            Instant now = Instant.now();

            RideSetup setup1 =
                    createRide(bike1, now);

            RideSetup setup2 =
                    secondBike.getValue()
                            ? createRide(bike2, now)
                            : null;

            ride1 = setup1.ride();

            ride2 = setup2 == null
                    ? null
                    : setup2.ride();

            bike1.showConfiguration(setup1);

            if (setup2 != null) {

                bike2.showConfiguration(setup2);

            } else {

                bike2.reset();
            }

            // Diagramm für neue Fahrt zurücksetzen
            speedChart.reset(
                    secondBike.getValue());

            startButton.setEnabled(false);
            secondBike.setEnabled(false);

            updateButton.setEnabled(true);
            stopButton.setEnabled(true);

            // Erste Minute aus InfluxDB laden
            updateRides();

        } catch (IllegalArgumentException ex) {

            Notification.show(
                    "Ungültige Konfiguration: "
                            + ex.getMessage());
        }
    }

    // =====================================
    // FAHRRAD MIT FACTORY ERZEUGEN
    // =====================================

    private RideSetup createRide(
            BikePanel panel,
            Instant now) {

        String type =
                panel.bikeType.getValue();

        String wheel =
                panel.wheelSize.getValue();

        String training =
                panel.trainingBike.getValue();

        Double target =
                panel.targetDistance.getValue();

        if (type == null
                || wheel == null
                || training == null) {

            throw new IllegalArgumentException(
                    panel.name
                            + ": Bitte alle Fahrradfelder auswählen.");
        }

        if (target == null
                || !Double.isFinite(target)
                || target <= 0) {

            throw new IllegalArgumentException(
                    panel.name
                            + ": Bitte gültige Zielstrecke eingeben.");
        }

        boolean isEBike =
                "E-Bike".equals(type);

        String batterySize =
                isEBike
                        ? panel.battery.getValue()
                        : null;

        if (isEBike && batterySize == null) {

            throw new IllegalArgumentException(
                    panel.name
                            + ": Bitte Akkugröße auswählen.");
        }

        // =====================================
        // STARTZEIT BESTIMMEN
        // =====================================

        String mode =
                panel.startMode.getValue();

        if (mode == null) {

            throw new IllegalArgumentException(
                    panel.name
                            + ": Bitte Startmodus auswählen.");
        }

        Instant start;
        String startText;

        if ("Jetzt".equals(mode)) {

            start = now.minusSeconds(60);

            startText =
                    "Jetzt (letzte Minute)";

        } else {

            LocalDateTime selected =
                    panel.startDate.getValue();

            if (selected == null) {

                throw new IllegalArgumentException(
                        panel.name
                                + ": Bitte Datum und Uhrzeit auswählen.");
            }

            start = selected
                    .atZone(
                            ZoneId.of("Europe/Berlin"))
                    .toInstant();

            startText = selected.format(
                    DateTimeFormatter.ofPattern(
                            "dd.MM.yyyy HH:mm"));
        }

        // =====================================
        // FACTORY PATTERN
        // =====================================

        int wheelNumber =
                Integer.parseInt(
                        wheel.substring(0, 2));

        Bike bike = BikeFactory.createBike(
                type,
                wheelNumber,
                batterySize
        );

        // =====================================
        // FAHRT MIT ECHTEN DATEN ANLEGEN
        // =====================================

        BikeRideSession ride =
                new BikeRideSession(
                        bike,
                        training,
                        start,
                        target,
                        bikeService
                );

        return new RideSetup(
                ride,
                bike.getType(),
                wheel,
                isEBike ? batterySize : "Kein Akku",
                training,
                startText,
                format(target, "km")
        );
    }

    // =====================================
    // GEMEINSAMES UPDATE
    // =====================================

    private void updateRides() {

        updateOneRide(ride1, bike1, 1);

        updateOneRide(ride2, bike2, 2);

        boolean firstActive =
                ride1 != null
                        && !ride1.isFinished();

        boolean secondActive =
                ride2 != null
                        && !ride2.isFinished();

        if (!firstActive && !secondActive) {

            updateButton.setEnabled(false);
            stopButton.setEnabled(false);

            startButton.setEnabled(true);
            secondBike.setEnabled(true);
        }
    }

    // =====================================
    // EINZELNE FAHRT AKTUALISIEREN
    // =====================================

    private void updateOneRide(
            BikeRideSession ride,
            BikePanel panel,
            int bikeNumber) {

        if (ride == null || ride.isFinished()) {
            return;
        }

        try {

            // Vorherige Werte merken
            int previousMinutes =
                    ride.getCompletedMinutes();

            double previousDistance =
                    ride.getTotalDistanceKm();

            // Nächste Minute aus InfluxDB
            BikeRideSession.UpdateStatus result =
                    ride.updateNextMinute();

            // =================================
            // DIAGRAMM AKTUALISIEREN
            // =================================

            // Nur erfolgreich verarbeitete Minuten
            // werden im Diagramm dargestellt.
            if (ride.getCompletedMinutes()
                    > previousMinutes) {

                double distanceThisMinute =
                        ride.getTotalDistanceKm()
                                - previousDistance;

                // km pro Minute in km/h umrechnen
                double speedThisMinuteKmh =
                        distanceThisMinute * 60.0;

                speedChart.addMinute(
                        bikeNumber,
                        ride.getCompletedMinutes(),
                        speedThisMinuteKmh
                );
            }

            // =================================
            // FAHRTWERTE ANZEIGEN
            // =================================

            if (ride.getCompletedMinutes() > 0) {

                panel.speed.setText(
                        format(
                                ride.getAverageSpeedKmh(),
                                "km/h"));

                panel.distance.setText(
                        format(
                                ride.getTotalDistanceKm(),
                                "km"));

                panel.remaining.setText(
                        format(
                                ride.getRemainingKm(),
                                "km"));
            }

            // =================================
            // STATUS ANZEIGEN
            // =================================

            switch (result) {

                case UPDATED -> panel.status.setText(
                        "Fahrt aktualisiert: "
                                + ride.getCompletedMinutes()
                                + " Minuten verarbeitet.");

                case WAITING -> panel.status.setText(
                        "Noch keine weitere vollständige "
                                + "Minute verfügbar.");

                case NO_DATA -> panel.status.setText(
                        "Keine gültigen Fahrtdaten "
                                + "für das nächste Minutenintervall.");

                case FINISHED -> panel.status.setText(
                        "Fahrt beendet.");

                case STOPPED -> panel.status.setText(
                        "Fahrt gestoppt.");
            }

        } catch (RuntimeException ex) {

            panel.status.setText(
                    "Messdaten konnten nicht geladen werden. "
                            + "Bitte VPN prüfen.");

            Notification.show(
                    "InfluxDB-Abfrage für "
                            + panel.name
                            + " fehlgeschlagen.");
        }
    }

    // =====================================
    // GEMEINSAMER STOP
    // =====================================

    private void stopRides() {

        if (ride1 != null) {

            ride1.stop();

            bike1.status.setText(
                    "Fahrt gestoppt.");
        }

        if (ride2 != null) {

            ride2.stop();

            bike2.status.setText(
                    "Fahrt gestoppt.");
        }

        updateButton.setEnabled(false);
        stopButton.setEnabled(false);

        startButton.setEnabled(true);
        secondBike.setEnabled(true);
    }

    // =====================================
    // ZWEI SPALTEN
    // =====================================

    private static HorizontalLayout twoColumns(
            VerticalLayout first,
            VerticalLayout second) {

        HorizontalLayout layout =
                new HorizontalLayout(first, second);

        layout.setWidthFull();

        layout.setAlignItems(
                FlexComponent.Alignment.STRETCH);

        first.setWidth("0px");
        second.setWidth("0px");

        layout.setFlexGrow(
                1,
                first,
                second);

        return layout;
    }

    // =====================================
    // ZAHLEN FORMATIEREN
    // =====================================

    private static String format(
            double value,
            String unit) {

        return String.format(
                Locale.GERMANY,
                "%.2f %s",
                value,
                unit
        );
    }

    // =====================================
    // WEISSE KARTE
    // =====================================

    private static VerticalLayout card(
            String title) {

        VerticalLayout layout =
                new VerticalLayout();

        layout.setPadding(true);
        layout.setSpacing(true);

        layout.getStyle()
                .set("background-color", "white")
                .set("border", "1px solid #dce2e8")
                .set("border-radius", "10px")
                .set("box-sizing", "border-box");

        layout.add(new H3(title));

        return layout;
    }

    // =====================================
    // KONFIGURATIONSZEILE
    // =====================================

    private static HorizontalLayout summaryRow(
            String title,
            Span value) {

        HorizontalLayout row =
                new HorizontalLayout();

        row.setWidthFull();

        row.setJustifyContentMode(
                FlexComponent.JustifyContentMode.BETWEEN);

        Span label = new Span(title);

        label.getStyle()
                .set("color", "#607080");

        value.getStyle()
                .set("font-weight", "600");

        row.add(label, value);

        return row;
    }

    // =====================================
    // KARTE FÜR FAHRTWERTE
    // =====================================

    private static VerticalLayout metric(
            String title,
            Span value) {

        VerticalLayout layout =
                new VerticalLayout();

        layout.setPadding(true);
        layout.setSpacing(false);

        layout.getStyle()
                .set("border", "1px solid #dce2e8")
                .set("border-radius", "8px");

        Span label = new Span(title);

        label.getStyle()
                .set("font-size", "13px")
                .set("color", "#607080");

        value.getStyle()
                .set("font-size", "22px")
                .set("font-weight", "700");

        layout.add(label, value);

        layout.setAlignItems(
                FlexComponent.Alignment.CENTER);

        return layout;
    }

    // =====================================
    // FAHRTKONFIGURATION
    // =====================================

    private record RideSetup(
            BikeRideSession ride,
            String type,
            String wheel,
            String battery,
            String trainingBike,
            String start,
            String target) {
    }

    // =====================================
    // FORMULAR UND DASHBOARD PRO FAHRRAD
    // =====================================

    private static class BikePanel {

        private final String name;

        private final VerticalLayout configuration;
        private final VerticalLayout dashboard;

        private final ComboBox<String> bikeType =
                new ComboBox<>("Fahrradtyp");

        private final ComboBox<String> wheelSize =
                new ComboBox<>("Radgröße");

        private final ComboBox<String> battery =
                new ComboBox<>("Akku (nur E-Bike)");

        private final ComboBox<String> trainingBike =
                new ComboBox<>("Trainingsbike");

        private final RadioButtonGroup<String> startMode =
                new RadioButtonGroup<>();

        private final DateTimePicker startDate =
                new DateTimePicker("Datum und Uhrzeit");

        private final NumberField targetDistance =
                new NumberField("Zielstrecke");

        // Konfiguration im Dashboard
        private final Span selectedType =
                new Span("–");

        private final Span selectedWheel =
                new Span("–");

        private final Span selectedBattery =
                new Span("–");

        private final Span selectedTraining =
                new Span("–");

        private final Span selectedStart =
                new Span("–");

        private final Span selectedTarget =
                new Span("–");

        // Fahrtwerte
        private final Span speed =
                new Span("– km/h");

        private final Span distance =
                new Span("– km");

        private final Span remaining =
                new Span("– km");

        private final Span status =
                new Span("Noch keine Fahrt gestartet.");

        private BikePanel(String name) {

            this.name = name;

            // =================================
            // FAHRRAD KONFIGURIEREN
            // =================================

            configuration = card(
                    name + " konfigurieren");

            bikeType.setItems(
                    "Gravel-Bike",
                    "E-Bike");

            bikeType.setValue("Gravel-Bike");

            wheelSize.setItems(
                    "26 Zoll (1,990 m)",
                    "28 Zoll (2,155 m)",
                    "29 Zoll (2,340 m)");

            wheelSize.setValue(
                    "28 Zoll (2,155 m)");

            battery.setItems(
                    "Klein",
                    "Mittel",
                    "Groß");

            battery.setValue("Mittel");
            battery.setVisible(false);

            bikeType.addValueChangeListener(event -> {

                battery.setVisible(
                        "E-Bike".equals(event.getValue()));
            });

            trainingBike.setItems(
                    "Bike L",
                    "Bike M",
                    "Bike R");

            trainingBike.setValue("Bike L");

            startMode.setLabel("Startzeit");

            startMode.setItems(
                    "Jetzt",
                    "Datum/Uhrzeit auswählen");

            startDate.setVisible(false);

            startMode.addValueChangeListener(event -> {

                startDate.setVisible(
                        "Datum/Uhrzeit auswählen"
                                .equals(event.getValue()));
            });

            startMode.setValue("Jetzt");

            targetDistance.setMin(0.1);
            targetDistance.setValue(1.0);

            targetDistance.setSuffixComponent(
                    new Span("km"));

            bikeType.setWidthFull();
            wheelSize.setWidthFull();
            battery.setWidthFull();
            trainingBike.setWidthFull();
            startDate.setWidthFull();
            targetDistance.setWidthFull();

            configuration.add(
                    bikeType,
                    wheelSize,
                    battery,
                    trainingBike,
                    startMode,
                    startDate,
                    targetDistance
            );

            // =================================
            // DASHBOARD
            // =================================

            dashboard = card(
                    name + " - Dashboard");

            VerticalLayout summary =
                    new VerticalLayout();

            summary.setPadding(false);
            summary.setSpacing(false);
            summary.setWidthFull();

            summary.add(
                    summaryRow(
                            "Fahrradtyp", selectedType),
                    summaryRow(
                            "Radgröße", selectedWheel),
                    summaryRow(
                            "Akku", selectedBattery),
                    summaryRow(
                            "Trainingsbike", selectedTraining),
                    summaryRow(
                            "Startzeit", selectedStart),
                    summaryRow(
                            "Zielstrecke", selectedTarget)
            );

            // =================================
            // GESCHWINDIGKEIT, STRECKE, REST
            // =================================

            VerticalLayout speedMetric =
                    metric(
                            "Durchschnittsgeschwindigkeit",
                            speed);

            VerticalLayout distanceMetric =
                    metric(
                            "Gefahrene Strecke",
                            distance);

            VerticalLayout remainingMetric =
                    metric(
                            "Reststrecke",
                            remaining);

            HorizontalLayout metrics =
                    new HorizontalLayout(
                            speedMetric,
                            distanceMetric,
                            remainingMetric);

            metrics.setWidthFull();

            speedMetric.setWidth("0px");
            distanceMetric.setWidth("0px");
            remainingMetric.setWidth("0px");

            metrics.setFlexGrow(
                    1,
                    speedMetric,
                    distanceMetric,
                    remainingMetric);

            status.getStyle()
                    .set("color", "#506070")
                    .set("background-color", "#eaf2f8")
                    .set("padding", "12px")
                    .set("border-radius", "6px");

            dashboard.add(
                    summary,
                    metrics,
                    status
            );
        }

        // =================================
        // KONFIGURATION ANZEIGEN
        // =================================

        private void showConfiguration(
                RideSetup setup) {

            selectedType.setText(
                    setup.type());

            selectedWheel.setText(
                    setup.wheel());

            selectedBattery.setText(
                    setup.battery());

            selectedTraining.setText(
                    setup.trainingBike());

            selectedStart.setText(
                    setup.start());

            selectedTarget.setText(
                    setup.target());

            speed.setText("– km/h");
            distance.setText("– km");
            remaining.setText("– km");

            status.setText(
                    "Lade Fahrtdaten ...");
        }

        // =================================
        // DASHBOARD ZURÜCKSETZEN
        // =================================

        private void reset() {

            selectedType.setText("–");
            selectedWheel.setText("–");
            selectedBattery.setText("–");
            selectedTraining.setText("–");
            selectedStart.setText("–");
            selectedTarget.setText("–");

            speed.setText("– km/h");
            distance.setText("– km");
            remaining.setText("– km");

            status.setText(
                    "Noch keine Fahrt gestartet.");
        }
    }
}
