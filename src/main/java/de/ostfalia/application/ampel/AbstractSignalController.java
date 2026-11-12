package de.ostfalia.application.ampel;

public abstract class AbstractSignalController {

    private SignalColor color = SignalColor.OFF;

    // Aktuelle Signalfarbe zurückgeben
    public SignalColor getColor() {
        return color;
    }

    // Signalfarbe ändern
    protected void setColor(SignalColor color) {
        this.color = color;
    }

    // Signal ausschalten
    public void turnOff() {
        setColor(SignalColor.OFF);
    }
}