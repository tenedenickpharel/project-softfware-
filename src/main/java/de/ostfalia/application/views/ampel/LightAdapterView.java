package de.ostfalia.application.views.ampel;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

import de.ostfalia.application.views.BasicLayout;
import de.ostfalia.application.ampel.Ampel;
import de.ostfalia.application.ampel.SignalColor;

@Route("SE/LightAdapter")
public class LightAdapterView extends BasicLayout {

    // Ampellogik von Nick
    private final Ampel ampel = new Ampel();

    // Farben der Ampeln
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

    // Zustandsanzeige
    private final Span nameStatus = new Span();
    private final Span trafficStatus = new Span();
    private final Span pedestrianStatus = new Span();
    private final Span powerStatus = new Span();
    private final Div phase = new Div();

    // Steuerungsname
    private final TextField nameField =
            new TextField("Steuerungsname");

    public LightAdapterView() {

        getTitle().setText("Ampelsteuerung");

        // Seitenmenü wie im Sprint-2-Mockup
        enableAmpelMenuStyle();

        // Hauptbereich
        Div content = new Div();

        content.getStyle()
                .set("width", "100%")
                .set("max-width", "1000px")
                .set("margin", "0 auto")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "20px")
                .set("color", "#142447");

        // Name der Steuerung
        nameField.setValue("Fußgängerübergang Am Exer");
        nameField.setWidthFull();

        nameField.addValueChangeListener(event -> {
            nameStatus.setText(event.getValue());
        });

        Div namePanel = new Div(nameField);

        namePanel.getStyle()
                .set("background-color", "#e8f0ff")
                .set("border", "1px solid #d5e2f5")
                .set("border-radius", "12px")
                .set("padding", "12px 20px");

        // Fahrbahnampel mit Philips Hue Bridge
        VerticalLayout trafficLight = createHousing(
                redLight,
                yellowLight,
                greenLight
        );

        VerticalLayout trafficCard = createCard(
                "Fahrbahnampel",
                "(Philips Hue Bridge)",
                trafficLight
        );

        // Fußgängerampel mit virtueller Lampe
        VerticalLayout pedestrianLight = createHousing(
                pedestrianRed,
                pedestrianGreen
        );

        VerticalLayout pedestrianCard = createCard(
                "Fußgängerampel",
                "(Virtuelle Lampe)",
                pedestrianLight
        );

        // Beide Ampeln nebeneinander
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

        // Sonderfall-Button
        Button specialButton = createButton(
                "ⓘ  Sonderfall",
                "#f1e6fa",
                "#6534a4"
        );

        specialButton.getStyle()
                .set("border", "1px solid #ad7bd6")
                .set("height", "55px");

        // ON: Ampel einschalten
        onButton.addClickListener(event -> {
            ampel.turnOn();
            updateView();
        });

        // OFF: Ampel ausschalten
        offButton.addClickListener(event -> {
            ampel.turnOff();
            updateView();
        });

        // Fußgänger: Grün anfordern
        pedestrianButton.addClickListener(event -> {
            ampel.requestPedestrian();
            updateView();
        });

        // Weiter: Nächste Ampelphase
        nextButton.addClickListener(event -> {
            ampel.nextPhase();
            updateView();
        });

        // Sonderfall aktivieren
        specialButton.addClickListener(event -> {
            ampel.activateSpecialCase();
            updateView();
        });

        // Vier normale Buttons in zwei Spalten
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

        // Zustandsanzeige
        H3 statusTitle = new H3("ⓘ  Aktueller Zustand");

        statusTitle.getStyle()
                .set("margin", "0 0 12px 0")
                .set("color", "#142447");

        Div statusDetails = new Div();

        statusDetails.add(
                createStatusRow(
                        "Steuerungsname:", nameStatus
                ),
                createStatusRow(
                        "Fahrbahn:", trafficStatus
                ),
                createStatusRow(
                        "Fußgänger:", pedestrianStatus
                ),
                createStatusRow(
                        "Steuerung:", powerStatus
                )
        );

        statusDetails.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "12px");

        // Aktuelle Phase
        phase.getStyle()
                .set("margin-top", "18px")
                .set("padding-top", "12px")
                .set("border-top", "1px solid #cbdcf5")
                .set("font-weight", "600");

        Div statusPanel = new Div();

        statusPanel.add(
                statusTitle,
                statusDetails,
                phase
        );

        statusPanel.getStyle()
                .set("background-color", "#e2eeff")
                .set("border", "1px solid #cbdcf5")
                .set("border-radius", "14px")
                .set("padding", "22px")
                .set("color", "#142447");

        // Alle Elemente anzeigen
        content.add(
                namePanel,
                ampeln,
                buttons,
                specialButton,
                statusPanel
        );

        // Inhalt im gemeinsamen Layout anzeigen
        setContent(content);

        // Anfangszustand anzeigen
        updateView();
    }

    // Ampelfarben und Zustand aktualisieren
    private void updateView() {

        SignalColor trafficColor =
                ampel.getTrafficColor();

        SignalColor pedestrianColor =
                ampel.getPedestrianColor();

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

        // Aktuelle Statuswerte
        nameStatus.setText(nameField.getValue());

        trafficStatus.setText(
                colorToGerman(trafficColor)
        );

        pedestrianStatus.setText(
                colorToGerman(pedestrianColor)
        );

        // Steuerungszustand
        if (ampel.getPhase() == Ampel.Phase.SPECIAL) {

            powerStatus.setText("Sonderfall aktiv");

        } else {

            powerStatus.setText(
                    ampel.isOn()
                            ? "Eingeschaltet"
                            : "Ausgeschaltet"
            );
        }

        // Phasenanzeige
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
                        "Sonderfall: Beide Ampeln zeigen Rot"
                );
                break;
        }
    }

    // Signalfarbe auf Deutsch übersetzen
    private String colorToGerman(SignalColor color) {

        switch (color) {

            case RED:
                return "Rot";

            case YELLOW:
                return "Gelb";

            case RED_YELLOW:
                return "Rot-Gelb";

            case GREEN:
                return "Grün";

            case OFF:
            default:
                return "Aus";
        }
    }

    // Eine Zeile für die Zustandsanzeige
    private Div createStatusRow(
            String label,
            Span value) {

        Span labelSpan = new Span(label);

        labelSpan.getStyle()
                .set("font-weight", "600");

        Div row = new Div(labelSpan, value);

        row.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("gap", "12px")
                .set("flex-wrap", "wrap");

        return row;
    }

    // Rundes Ampellicht erstellen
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

    // Dunkles Ampelgehäuse erstellen
    private VerticalLayout createHousing(
            Div... lights) {

        VerticalLayout housing =
                new VerticalLayout(lights);

        housing.setWidth(null);
        housing.setPadding(false);
        housing.setSpacing(false);

        housing.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        housing.getStyle()
                .set("background-color", "#242830")
                .set("border-radius", "14px")
                .set("padding", "15px")
                .set("gap", "12px");

        return housing;
    }

    // Karte für une Ampel
    private VerticalLayout createCard(
            String name,
            String description,
            VerticalLayout housing) {

        H3 heading = new H3(name);
        Span subtitle = new Span(description);

        heading.getStyle()
                .set("color", "#142447")
                .set("margin", "0");

        subtitle.getStyle()
                .set("color", "#142447");

        VerticalLayout card = new VerticalLayout(
                heading,
                subtitle,
                housing
        );

        card.setWidthFull();
        card.setPadding(false);
        card.setSpacing(false);

        card.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        card.getStyle()
                .set("background-color", "#f3f7ff")
                .set("border", "1px solid #d5e2f5")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("gap", "12px")
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        return card;
    }

    // Farbigen Steuerungsbutton erstellen
    private Button createButton(
            String text,
            String background,
            String color) {

        Button button = new Button(text);

        button.setWidthFull();

        button.getStyle()
                .set("background-color", background)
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