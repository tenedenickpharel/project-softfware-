package de.ostfalia.application.ampel;

public class Ampel {

    // Mögliche Ampelphasen
    public enum Phase {
        OFF,
        CAR_GREEN,
        CAR_YELLOW,
        PEDESTRIAN_GREEN,
        CAR_RED_YELLOW,
        SPECIAL
    }

    // Die beiden Signale
    private final TrafficSignal trafficSignal =
            new TrafficSignal();

    private final PedestrianSignal pedestrianSignal =
            new PedestrianSignal();

    // Anfangszustand: ausgeschaltet
    private Phase phase = Phase.OFF;

    // Ampel einschalten
    public void turnOn() {

        pedestrianSignal.turnRed();
        trafficSignal.turnGreen();

        phase = Phase.CAR_GREEN;
    }

    // Ampel ausschalten
    public void turnOff() {

        trafficSignal.turnOff();
        pedestrianSignal.turnOff();

        phase = Phase.OFF;
    }

    // Fußgänger fordert Grün an
    public void requestPedestrian() {

        if (phase != Phase.CAR_GREEN) {
            return;
        }

        trafficSignal.turnYellow();
        pedestrianSignal.turnRed();

        phase = Phase.CAR_YELLOW;
    }

    // Zur nächsten Ampelphase wechseln
    public void nextPhase() {

        switch (phase) {

            case CAR_YELLOW:

                // Fahrbahn Rot, Fußgänger Grün
                trafficSignal.turnRed();
                pedestrianSignal.turnGreen();

                phase = Phase.PEDESTRIAN_GREEN;
                break;

            case PEDESTRIAN_GREEN:

                // Fußgänger Rot, Fahrbahn Rot-Gelb
                pedestrianSignal.turnRed();
                trafficSignal.turnRedYellow();

                phase = Phase.CAR_RED_YELLOW;
                break;

            case CAR_RED_YELLOW:

                // Fahrbahn Grün, Fußgänger Rot
                pedestrianSignal.turnRed();
                trafficSignal.turnGreen();

                phase = Phase.CAR_GREEN;
                break;

            case CAR_GREEN:
            case OFF:
            default:
                // Ohne Anforderung kein Wechsel
                break;
        }
    }

    // Aktuelle Fahrbahnfarbe
    public SignalColor getTrafficColor() {
        return trafficSignal.getColor();
    }

    // Aktuelle Fußgängerfarbe
    public SignalColor getPedestrianColor() {
        return pedestrianSignal.getColor();
    }

    // Aktuelle Phase zurückgeben
    public Phase getPhase() {
        return phase;
    }

    // Prüfen, ob die Ampel eingeschaltet ist
    public boolean isOn() {
        return phase != Phase.OFF;
    }
    // Sonderfall: Beide Ampeln zeigen Rot
    public void activateSpecialCase() {
        trafficSignal.turnRed();
        pedestrianSignal.turnRed();
        phase = Phase.SPECIAL;
    }
}