package de.ostfalia.se.lamp.controller;

import de.ostfalia.se.lamp.model.ILamp;
import de.ostfalia.application.ampel.TrafficSignal;
import de.ostfalia.application.ampel.SignalColor;

import java.awt.Color;
import java.io.IOException;

public class HueLampController extends AbstractLampController {

    public HueLampController(ILamp lamp) {
        super(lamp);
    }

    public void updateSignal(TrafficSignal signal) throws IOException {
        updateSignal(signal.getColor());
    }

    public void updateSignal(SignalColor color) throws IOException {
        switch (color) {
            case OFF:
                turnOff();
                break;

            case RED:
                turnOn(Color.RED);
                break;

            case YELLOW:
                turnOn(Color.WHITE);
                break;

            case RED_YELLOW:
                turnOn(Color.MAGENTA);
                break;

            case GREEN:
                turnOn(Color.GREEN);
                break;
        }
    }
}