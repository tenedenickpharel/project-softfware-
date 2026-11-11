package de.ostfalia.application.ampel;

public class TrafficSignal extends AbstractSignalController {

    public void turnRed() {
        setColor(SignalColor.RED);
    }

    public void turnYellow() {
        setColor(SignalColor.YELLOW);
    }

    public void turnGreen() {
        setColor(SignalColor.GREEN);
    }
}