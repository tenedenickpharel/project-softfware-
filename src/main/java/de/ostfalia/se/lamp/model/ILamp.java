package de.ostfalia.se.lamp.model;

import java.awt.*;
import java.io.IOException;

public interface ILamp {

    /**
     * @brief Switches on the Lamp, keeping current color and intensity values
     * @throws IOException
     */
    void switchOn() throws IOException;

    /**
     * @brief Switches on the Lamp, keeping the current color but using the provided intensity
     * @param intensity 0..1
     * @note Setting the intensity to 0 may result in undefined behavior e.g. turning the lamp off
     * or keeping it on at no light emission
     * @throws IOException
     */
    void switchOn(float intensity) throws IOException;

    /**
     * @brief Switches on the Lamp, setting the color from the provided Color object and keeping
     * the current intensity
     * @param color Color Object, only hue and saturation are used. Brightness and alpha channel
     * are ignored,
     * use switchOn(float) or setIntensity(float) to change the intensity
     * @throws IOException
     */
    void switchOn(Color color) throws IOException;

    /**
     * @brief Switches off the lamp. Intensity and color of the lamp should be left unchanged
     * @throws IOException
     */
    void switchOff() throws IOException;

    /**
     * @brief Sets the color of the Lamp, the intensity is left unchanged
     * @param color Color Object, only hue and saturation are used. Brightness and alpha channel
     * are ignored,
     * use setIntensity(float) to change the intensity
     * @throws IOException
     */
    void setColor(Color color) throws IOException;

    /**
     * @brief Sets the Intensity of the Lamp
     * @param intensity at a scale 0 .. 1
     * @note Setting the intensity to 0 may result in undefined behavior e.g. turning the lamp off
     * or keeping it on at no light emission
     * @throws IOException
     */
    void setIntensity(float intensity) throws IOException;

    /**
     * @brief Gets the current color of the Lamp without its intensity
     * @return Color at full brightness with alpha 255, the intensity is provided by getIntensity()
     * @throws IOException
     */
    Color getColor() throws IOException;

    /**
     * @brief Gets the intensity of the Lamp
     * @return intensity at a scale 0 .. 1
     * @throws IOException
     */
    float getIntensity() throws IOException;

    /**
     * @brief Gets the current operation state of the Lamp
     * @note A Lamp emitting light at an intensity of 0 may be treated on or off. Concrete mapping
     * is implementation defined
     * @return boolsch state
     * @throws IOException
     */
    boolean getState() throws IOException;
}
