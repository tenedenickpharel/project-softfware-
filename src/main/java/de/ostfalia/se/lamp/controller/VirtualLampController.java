
package de.ostfalia.se.lamp.controller;

import de.ostfalia.se.lamp.model.VirtualLamp;
import de.ostfalia.application.ampel.Ampel;
import de.ostfalia.application.ampel.SignalColor;

import java.awt.Color;
import java.io.IOException;

public class VirtualLampController extends AbstractLampController {

    public VirtualLampController() {
        super(new VirtualLamp());
    }

    public void updateSignal(Ampel ampel) throws IOException {
        SignalColor color = ampel.getTrafficColor();

        switch (color) {
            case OFF:
                turnOff();
                break;
            case RED:
                turnOn(Color.RED);
                break;
            case YELLOW:
                turnOn(Color.YELLOW);
                break;
            case RED_YELLOW:
                turnOn(Color.ORANGE);
                break;
            case GREEN:
                turnOn(Color.GREEN);
                break;
        }
    }

    public void updatePedestrianSignal(Ampel ampel) throws IOException {
        SignalColor color = ampel.getPedestrianColor();

        switch (color) {
            case OFF:
                turnOff();
                break;
            case RED:
                turnOn(Color.RED);
                break;
            case GREEN:
                turnOn(Color.GREEN);
                break;
            default:
                turnOff();
                break;
        }
    }
}
