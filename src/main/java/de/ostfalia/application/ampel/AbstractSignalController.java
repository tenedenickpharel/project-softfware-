package de.ostfalia.application.ampel;

public abstract class AbstractSignalController {
    private SignalColor color = SignalColor.RED;

    public SignalColor getColor() {
        return color;
    }

    protected void setColor(SignalColor color) {
        this.color = color;
    }
}