package de.ostfalia.se.lamp.controller;

import de.ostfalia.se.lamp.model.ILamp;
import java.awt.Color;
import java.io.IOException;

public abstract class AbstractLampController {

    protected final ILamp lamp;

    public AbstractLampController(ILamp lamp) {
        this.lamp = lamp;
    }

    protected void turnOn() throws IOException {
        lamp.switchOn();
    }

    protected void turnOn(Color color) throws IOException {
        lamp.switchOn(color);
    }

    protected void turnOff() throws IOException {
        lamp.switchOff();
    }

    protected void changeColor(Color color) throws IOException {
        lamp.setColor(color);
    }

    protected void changeIntensity(float intensity) throws IOException {
        lamp.setIntensity(intensity);
    }
}