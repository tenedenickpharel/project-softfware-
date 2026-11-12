package de.ostfalia.application.ampel;

public class PedestrianSignal extends AbstractSignalController {

    public void turnRed() {
        setColor(SignalColor.RED);
    }

    public void turnGreen() {
        setColor(SignalColor.GREEN);
    }
}