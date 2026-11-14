package de.ostfalia.application.views.ampel;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import de.ostfalia.application.ampel.Ampel;
import de.ostfalia.application.ampel.SignalColor;
import de.ostfalia.se.lamp.controller.HueLampController;
import de.ostfalia.se.lamp.model.Java2HueLampAdapter;

import java.io.IOException;

@Route("SE/LightAdapter")
public class LightAdapterView extends VerticalLayout {

    // Ampellogik
    private final Ampel ampel = new Ampel();
    private final Java2HueLampAdapter hueLamp = new Java2HueLampAdapter();
    private final HueLampController hueLampController =
            new HueLampController(hueLamp);

    // Farben
    private static final String INACTIVE = "#505761";
    private static final String RED = "#ff4545";
    private static final String YELLOW = "#ffcf33";
    private static final String GREEN = "#20d96c";

    // Fahrbahnampel
    private final Div redLight = createLight(INACTIVE);
    private final Div yellowLight = createLight(INACTIVE);
    private final Div greenLight = createLight(INACTIVE);

    // Fußgängerampel
    private final Div pedestrianRed = createLight(INACTIVE);
    private final Div pedestrianGreen = createLight(INACTIVE);

    // Phasenanzeige
    private final Div phase = new Div();

    public LightAdapterView() {

        // Hintergrund der Webseite
        setWidthFull();
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background", "#ffffff")
                .set("color", "#142447")
                .set("min-height", "100vh")
                .set("padding", "24px")
                .set("box-sizing", "border-box");

        // Hauptbereich
        Div content = new Div();

        content.getStyle()
                .set("width", "100%")
                .set("max-width", "950px")
                .set("margin", "0 auto")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "24px");

        // Seitentitel
        H2 title = new H2("Ampelsteuerung");

        title.getStyle()
                .set("color", "#142447")
                .set("margin", "0");

        // Fahrbahnampel erstellen
        VerticalLayout trafficLight = createHousing(
                redLight,
                yellowLight,
                greenLight
        );

        VerticalLayout trafficCard = createCard(
                "Fahrbahnampel",
                trafficLight
        );

        // Fußgängerampel erstellen
        VerticalLayout pedestrianLight = createHousing(
                pedestrianRed,
                pedestrianGreen
        );

        VerticalLayout pedestrianCard = createCard(
                "Fußgängerampel",
                pedestrianLight
        );

        // Ampeln nebeneinander anzeigen
        Div ampeln = new Div();
        ampeln.add(trafficCard, pedestrianCard);

        ampeln.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(2, minmax(0, 1fr))")
                .set("gap", "20px")
                .set("width", "100%");

        // Steuerungsbuttons
        Button onButton = createButton(
                "⏻  ON",
                "#e4f8ea",
                "#136f36"
        );

        Button offButton = createButton(
                "⏻  OFF",
                "#fde8e8",
                "#ab2020"
        );

        Button pedestrianButton = createButton(
                "🚶  Fußgänger",
                "#e2eeff",
                "#1552a0"
        );

        Button nextButton = createButton(
                "▷  Weiter",
                "#e2eeff",
                "#1552a0"
        );

        // ON: Ampel einschalten
        onButton.addClickListener(event -> {
            ampel.turnOn();
            updateHueLamp();
            updateView();
        });

        // OFF: Ampel ausschalten
        offButton.addClickListener(event -> {
            ampel.turnOff();
            updateHueLamp();
            updateView();
        });

        // Fußgänger: Grün anfordern
        pedestrianButton.addClickListener(event -> {
            ampel.requestPedestrian();
            updateHueLamp();
            updateView();
        });

        // Weiter: Nächste Phase
        nextButton.addClickListener(event -> {
            ampel.nextPhase();
            updateHueLamp();
            updateView();
        });

        // Hue brightness and live state controls
        NumberField brightnessField = new NumberField("Helligkeit (%)");
        brightnessField.setMin(0);
        brightnessField.setMax(100);
        brightnessField.setStep(1);
        brightnessField.setValue(50.0);
        brightnessField.setWidthFull();

        Button applyBrightnessButton = createButton(
                "Helligkeit anwenden",
                "#e2eeff",
                "#1552a0"
        );
        Span hueStatus = new Span("Hue-Status noch nicht abgefragt");
        Button refreshStatusButton = createButton(
                "Hue-Status aktualisieren",
                "#e2eeff",
                "#1552a0"
        );

        applyBrightnessButton.addClickListener(event -> {
            Double percent = brightnessField.getValue();
            if (percent == null || percent < 0 || percent > 100) {
                Notification.show("Bitte eine Helligkeit zwischen 0 und 100 % eingeben.");
                return;
            }
            try {
                hueLamp.setIntensity(percent.floatValue() / 100.0f);
                refreshHueStatus(hueStatus);
                Notification.show("Hue-Helligkeit wurde gesetzt.");
            } catch (IOException exception) {
                Notification.show("Helligkeit konnte nicht gesetzt werden. Bitte VPN und Pi-Proxy prüfen.");
            }
        });

        refreshStatusButton.addClickListener(event -> refreshHueStatus(hueStatus));

        VerticalLayout hueControls = new VerticalLayout(
                new H3("Hue-Lampe: Intensität und Status"),
                brightnessField,
                applyBrightnessButton,
                refreshStatusButton,
                hueStatus
        );
        hueControls.setWidthFull();
        hueControls.setPadding(true);
        hueControls.setSpacing(true);
        hueControls.getStyle()
                .set("background", "#f3f7ff")
                .set("border", "1px solid #d5e2f5")
                .set("border-radius", "16px");

        // Buttons in zwei Spalten
        Div buttons = new Div();

        buttons.add(
                onButton,
                offButton,
                pedestrianButton,
                nextButton
        );

        buttons.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(2, minmax(0, 1fr))")
                .set("gap", "14px")
                .set("width", "100%");

        // Aktuelle Ampelphase
        phase.getStyle()
                .set("background", "#e2eeff")
                .set("color", "#142447")
                .set("padding", "20px")
                .set("border-radius", "12px")
                .set("font-weight", "600")
                .set("text-align", "center")
                .set("box-sizing", "border-box")
                .set("width", "100%");

        // Oberfläche zusammenstellen
        content.add(
                title,
                ampeln,
                buttons,
                hueControls,
                phase
        );

        add(content);

        // Anfangszustand anzeigen
        updateView();
    }

    private void updateHueLamp() {
        try {
            hueLampController.updateSignal(ampel.getTrafficColor());
        } catch (IOException exception) {
            Notification.show(
                    "Hue-Lampe konnte nicht aktualisiert werden. Bitte VPN und Pi-Proxy prüfen."
            );
        }
    }

    private void refreshHueStatus(Span status) {
        try {
            boolean on = hueLamp.getState();
            int percent = Math.round(hueLamp.getIntensity() * 100);
            java.awt.Color color = hueLamp.getColor();
            status.setText(String.format(
                    "Status: %s · Helligkeit: %d %% · Farbe: #%02X%02X%02X",
                    on ? "AN" : "AUS",
                    percent,
                    color.getRed(),
                    color.getGreen(),
                    color.getBlue()
            ));
        } catch (IOException exception) {
            status.setText("Hue-Status konnte nicht gelesen werden. Bitte VPN und Pi-Proxy prüfen.");
            Notification.show("Hue-Status konnte nicht gelesen werden.");
        }
    }

    // Ampelfarben und Text aktualisieren
    private void updateView() {

        SignalColor trafficColor = ampel.getTrafficColor();
        SignalColor pedestrianColor = ampel.getPedestrianColor();

        // Fahrbahnampel: Rot
        redLight.getStyle().set(
                "background-color",
                trafficColor == SignalColor.RED
                        || trafficColor == SignalColor.RED_YELLOW
                        ? RED : INACTIVE
        );

        // Fahrbahnampel: Gelb
        yellowLight.getStyle().set(
                "background-color",
                trafficColor == SignalColor.YELLOW
                        || trafficColor == SignalColor.RED_YELLOW
                        ? YELLOW : INACTIVE
        );

        // Fahrbahnampel: Grün
        greenLight.getStyle().set(
                "background-color",
                trafficColor == SignalColor.GREEN
                        ? GREEN : INACTIVE
        );

        // Fußgängerampel: Rot
        pedestrianRed.getStyle().set(
                "background-color",
                pedestrianColor == SignalColor.RED
                        ? RED : INACTIVE
        );

        // Fußgängerampel: Grün
        pedestrianGreen.getStyle().set(
                "background-color",
                pedestrianColor == SignalColor.GREEN
                        ? GREEN : INACTIVE
        );

        // Aktuelle Phase als Text anzeigen
        switch (ampel.getPhase()) {

            case OFF:
                phase.setText(
                        "Aktuelle Phase: Ampel ausgeschaltet"
                );
                break;

            case CAR_GREEN:
                phase.setText(
                        "Aktuelle Phase: Fahrbahn Grün / Fußgänger Rot"
                );
                break;

            case CAR_YELLOW:
                phase.setText(
                        "Aktuelle Phase: Fahrbahn Gelb / Fußgänger Rot"
                );
                break;

            case PEDESTRIAN_GREEN:
                phase.setText(
                        "Aktuelle Phase: Fahrbahn Rot / Fußgänger Grün"
                );
                break;

            case CAR_RED_YELLOW:
                phase.setText(
                        "Aktuelle Phase: Fahrbahn Rot-Gelb / Fußgänger Rot"
                );
                break;

            case SPECIAL:
                phase.setText(
                        "Aktuelle Phase: Fahrbahn Rot / Fußgänger Rot"
                );
                break;

            default:
                phase.setText(
                        "Aktuelle Phase: Unbekannt"
                );
                break;
        }
    }

    // Rundes Licht erstellen
    private Div createLight(String color) {

        Div light = new Div();

        light.getStyle()
                .set("width", "60px")
                .set("height", "60px")
                .set("min-width", "60px")
                .set("min-height", "60px")
                .set("border-radius", "50%")
                .set("background-color", color);

        return light;
    }

    // Dunkles Ampelgehäuse
    private VerticalLayout createHousing(Div... lights) {

        VerticalLayout housing = new VerticalLayout(lights);

        housing.setWidth(null);
        housing.setPadding(false);
        housing.setSpacing(false);

        housing.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        housing.getStyle()
                .set("background", "#242830")
                .set("border-radius", "14px")
                .set("padding", "15px")
                .set("gap", "12px");

        return housing;
    }

    // Karte für eine Ampel
    private VerticalLayout createCard(
            String name,
            VerticalLayout housing) {

        H3 heading = new H3(name);
        Span simulation = new Span("(Simulation)");

        heading.getStyle()
                .set("color", "#142447")
                .set("margin", "0");

        simulation.getStyle()
                .set("color", "#142447");

        VerticalLayout card = new VerticalLayout(
                heading,
                simulation,
                housing
        );

        card.setWidthFull();
        card.setPadding(false);
        card.setSpacing(false);

        card.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        card.getStyle()
                .set("background", "#f3f7ff")
                .set("border", "1px solid #d5e2f5")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("gap", "12px")
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        return card;
    }

    // Farbigen Button erstellen
    private Button createButton(
            String text,
            String background,
            String color) {

        Button button = new Button(text);

        button.setWidthFull();

        button.getStyle()
                .set("background", background)
                .set("color", color)
                .set("border", "1px solid #b9d2f5")
                .set("border-radius", "10px")
                .set("font-weight", "600")
                .set("height", "55px")
                .set("min-width", "0")
                .set("box-sizing", "border-box");

        return button;
    }
}
