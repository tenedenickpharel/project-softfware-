package de.ostfalia.se.lamp.model;

import java.awt.*;
import java.io.IOException;

public class VirtualLamp implements ILamp {
    private boolean state = false;
    private Color color = Color.WHITE;
    private float intensity = 1.0f;

    @Override
    public void switchOn() throws IOException {
        state = true;

    }

    @Override
    public void switchOn(float intensity) throws IOException {
        this.intensity = intensity;
        this.state = true;

    }

    @Override
    public void switchOn(Color color) throws IOException {
        this.color = color;
        this.state = true;

    }

    @Override
    public void switchOff() throws IOException {
        this.state = false;


    }

    @Override
    public void setColor(Color color) throws IOException {
        this.color = color;

    }

    @Override
    public void setIntensity(float intensity) throws IOException {
        this.intensity = intensity;

    }

    @Override
    public Color getColor() throws IOException {
        return this.color;
    }

    @Override
    public float getIntensity() throws IOException {
        return this.intensity;
    }

    @Override
    public boolean getState() throws IOException {
        return this.state;
    }
}
