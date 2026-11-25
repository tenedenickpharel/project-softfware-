
package de.ostfalia.application.views.bike;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Route("SE/BikeDashboard")
@PageTitle("Bike-Dashboard")
public class BikeDashboardView extends VerticalLayout {

    public BikeDashboardView() {

        // Grundlayout der Seite
        setWidthFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background-color", "#f5f6f8")
                .set("min-height", "100vh")
                .set("box-sizing", "border-box");

        // Überschrift
        H2 title = new H2("Bike-Dashboard");
        title.getStyle().set("margin-bottom", "0");

        Span subtitle = new Span(
                "Serie 2 – Basisprodukt (ein Fahrrad)");

        subtitle.getStyle()
                .set("color", "#607080")
                .set("margin-bottom", "16px");

        // =====================================
        // LINKE KARTE: Fahrrad konfigurieren
        // =====================================

        VerticalLayout configuration =
                createCard("Fahrrad konfigurieren");

        // Fahrradtyp
        ComboBox<String> bikeType =
                new ComboBox<>("Fahrradtyp");

        bikeType.setItems("Gravel-Bike", "E-Bike");
        bikeType.setValue("Gravel-Bike");
        bikeType.setWidthFull();

        // Radgröße
        ComboBox<String> wheelSize =
                new ComboBox<>("Radgröße");

        wheelSize.setItems(
                "26 Zoll (1,990 m)",
                "28 Zoll (2,155 m)",
                "29 Zoll (2,340 m)"
        );

        wheelSize.setValue("28 Zoll (2,155 m)");
        wheelSize.setWidthFull();

        // Akku
        ComboBox<String> battery =
                new ComboBox<>("Akku (nur E-Bike)");

        battery.setItems("Klein", "Mittel", "Groß");
        battery.setValue("Mittel");
        battery.setWidthFull();
        battery.setVisible(false);

        // Akku nur für E-Bikes anzeigen
        bikeType.addValueChangeListener(event -> {
            boolean isEBike =
                    "E-Bike".equals(event.getValue());

            battery.setVisible(isEBike);
        });

        // Trainingsrad
        ComboBox<String> trainingBike =
                new ComboBox<>("Trainingsbike");

        trainingBike.setItems(
                "Bike L", "Bike M", "Bike R");

        trainingBike.setValue("Bike L");
        trainingBike.setWidthFull();

        // Startzeit
        RadioButtonGroup<String> startMode =
                new RadioButtonGroup<>();

        startMode.setLabel("Startzeit");
        startMode.setItems(
                "Jetzt", "Datum/Uhrzeit auswählen");

        DateTimePicker startDate =
                new DateTimePicker("Datum und Uhrzeit");

        startDate.setWidthFull();
        startDate.setVisible(false);

        startMode.addValueChangeListener(event -> {
            boolean chooseDate =
                    "Datum/Uhrzeit auswählen"
                            .equals(event.getValue());

            startDate.setVisible(chooseDate);
        });

        startMode.setValue("Jetzt");

        // Zielstrecke
        NumberField targetDistance =
                new NumberField("Zielstrecke");

        targetDistance.setMin(0.1);
        targetDistance.setValue(5.0);
        targetDistance.setWidthFull();

        targetDistance.setSuffixComponent(
                new Span("km"));

        // Eingabefelder hinzufügen
        configuration.add(
                bikeType,
                wheelSize,
                battery,
                trainingBike,
                startMode,
                startDate,
                targetDistance
        );

        // =====================================
        // RECHTE KARTE: Dashboard
        // =====================================

        VerticalLayout dashboard =
                createCard("Dashboard");

        // Zusammenfassung der Konfiguration
        H3 configTitle = new H3("Konfiguration");

        Span selectedType = new Span("–");
        Span selectedWheel = new Span("–");
        Span selectedBattery = new Span("–");
        Span selectedTrainingBike = new Span("–");
        Span selectedStart = new Span("–");
        Span selectedTarget = new Span("–");

        VerticalLayout summary = new VerticalLayout();

        summary.setPadding(false);
        summary.setSpacing(false);
        summary.setWidthFull();

        summary.add(
                summaryRow("Fahrradtyp", selectedType),
                summaryRow("Radgröße", selectedWheel),
                summaryRow("Akku", selectedBattery),
                summaryRow("Trainingsbike", selectedTrainingBike),
                summaryRow("Startzeit", selectedStart),
                summaryRow("Zielstrecke", selectedTarget)
        );

        // Drei Kennzahlen nebeneinander
        HorizontalLayout metrics =
                new HorizontalLayout();

        metrics.setWidthFull();
        metrics.setSpacing(true);

        VerticalLayout speedMetric =
                createMetric(
                        "Durchschnittsgeschwindigkeit",
                        "– km/h");

        VerticalLayout distanceMetric =
                createMetric(
                        "Gefahrene Strecke",
                        "– km");

        VerticalLayout remainingMetric =
                createMetric(
                        "Reststrecke",
                        "– km");

        metrics.add(
                speedMetric,
                distanceMetric,
                remainingMetric
        );

        speedMetric.setWidth("0px");
        distanceMetric.setWidth("0px");
        remainingMetric.setWidth("0px");

        metrics.setFlexGrow(
                1,
                speedMetric,
                distanceMetric,
                remainingMetric
        );

        // Hinweistext
        Span status = new Span(
                "Noch keine Fahrt konfiguriert.");

        status.getStyle()
                .set("color", "#506070")
                .set("background-color", "#eaf2f8")
                .set("padding", "12px")
                .set("border-radius", "6px")
                .set("width", "100%")
                .set("box-sizing", "border-box");

        dashboard.add(
                configTitle,
                summary,
                metrics,
                status
        );

        // =====================================
        // BUTTON: Fahrt starten
        // =====================================

        Button startButton =
                new Button("Fahrt starten");

        startButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        startButton.setWidthFull();

        startButton.addClickListener(event -> {

            Double target = targetDistance.getValue();

            // Zielstrecke prüfen
            if (target == null
                    || !Double.isFinite(target)
                    || target <= 0) {

                Notification.show(
                        "Bitte eine gültige Zielstrecke eingeben.");
                return;
            }

            // Startzeit prüfen
            boolean customDate =
                    "Datum/Uhrzeit auswählen"
                            .equals(startMode.getValue());

            LocalDateTime selectedDate =
                    startDate.getValue();

            if (customDate && selectedDate == null) {
                Notification.show(
                        "Bitte Datum und Uhrzeit auswählen.");
                return;
            }

            // Gewählte Daten übernehmen
            selectedType.setText(
                    bikeType.getValue());

            selectedWheel.setText(
                    wheelSize.getValue());

            selectedBattery.setText(
                    "E-Bike".equals(bikeType.getValue())
                            ? battery.getValue()
                            : "Kein Akku"
            );

            selectedTrainingBike.setText(
                    trainingBike.getValue());

            // Startzeit anzeigen
            if (customDate) {

                DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern(
                                "dd.MM.yyyy HH:mm");

                selectedStart.setText(
                        selectedDate.format(formatter));

            } else {
                selectedStart.setText("Jetzt");
            }

            selectedTarget.setText(
                    String.format(
                            Locale.GERMANY,
                            "%.2f km",
                            target
                    )
            );

            status.setText(
                    "Konfiguration übernommen. "
                            + "Die Fahrtberechnung wird "
                            + "später angebunden.");

            Notification.show(
                    "Fahrrad erfolgreich konfiguriert!");
        });

        configuration.add(startButton);

        // =====================================
        // BEIDE KARTEN NEBENEINANDER
        // =====================================

        HorizontalLayout content =
                new HorizontalLayout();

        content.setWidthFull();
        content.setSpacing(true);
        content.setAlignItems(
                FlexComponent.Alignment.STRETCH);

        configuration.setWidth("0px");
        dashboard.setWidth("0px");

        content.add(configuration, dashboard);

        // Links ca. 42 %, rechts ca. 58 %
        content.setFlexGrow(4, configuration);
        content.setFlexGrow(6, dashboard);

        add(title, subtitle, content);
    }

    // =====================================
    // HILFSMETHODE: Weiße Karte
    // =====================================

    private VerticalLayout createCard(String title) {

        VerticalLayout card =
                new VerticalLayout();

        card.setPadding(true);
        card.setSpacing(true);
        card.setWidthFull();

        card.getStyle()
                .set("background-color", "white")
                .set("border", "1px solid #dce2e8")
                .set("border-radius", "10px")
                .set("box-sizing", "border-box");

        H3 heading = new H3(title);
        heading.getStyle().set("margin-top", "0");

        card.add(heading);

        return card;
    }

    // =====================================
    // HILFSMETHODE: Zusammenfassungszeile
    // =====================================

    private HorizontalLayout summaryRow(
            String label, Span value) {

        HorizontalLayout row =
                new HorizontalLayout();

        row.setWidthFull();

        row.setJustifyContentMode(
                FlexComponent.JustifyContentMode.BETWEEN);

        Span labelText = new Span(label);

        labelText.getStyle()
                .set("color", "#506070");

        value.getStyle()
                .set("font-weight", "600")
                .set("text-align", "right");

        row.add(labelText, value);

        row.getStyle()
                .set("border-bottom",
                        "1px solid #eef0f2")
                .set("padding", "7px 0");

        return row;
    }

    // =====================================
    // HILFSMETHODE: Fahrtwert-Karte
    // =====================================

    private VerticalLayout createMetric(
            String title, String value) {

        VerticalLayout metric =
                new VerticalLayout();

        metric.setPadding(true);
        metric.setSpacing(false);

        metric.getStyle()
                .set("border", "1px solid #dce2e8")
                .set("border-radius", "8px")
                .set("box-sizing", "border-box")
                .set("text-align", "center");

        Span metricTitle = new Span(title);

        metricTitle.getStyle()
                .set("font-size", "13px")
                .set("color", "#506070");

        Span metricValue = new Span(value);

        metricValue.getStyle()
                .set("font-size", "24px")
                .set("font-weight", "700")
                .set("color", "#1e3042");

        metric.add(metricTitle, metricValue);

        metric.setAlignItems(
                FlexComponent.Alignment.CENTER);

        return metric;
    }
}
