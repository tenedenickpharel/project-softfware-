package de.ostfalia.application.ampel;

public class TrafficSignal
        extends AbstractSignalController {

    // Fahrbahnampel auf Rot setzen
    public void turnRed() {
        setColor(SignalColor.RED);
    }

    // Fahrbahnampel auf Gelb setzen
    public void turnYellow() {
        setColor(SignalColor.YELLOW);
    }

    // Fahrbahnampel auf Rot-Gelb setzen
    public void turnRedYellow() {
        setColor(SignalColor.RED_YELLOW);
    }

    // Fahrbahnampel auf Grün setzen
    public void turnGreen() {
        setColor(SignalColor.GREEN);
    }
}