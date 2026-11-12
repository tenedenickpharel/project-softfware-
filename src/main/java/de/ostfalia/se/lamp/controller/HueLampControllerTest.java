
package de.ostfalia.se.lamp.controller;

import de.ostfalia.se.lamp.model.VirtualLamp;
import de.ostfalia.application.ampel.TrafficSignal;

import java.awt.Color;
import java.io.IOException;

public class HueLampControllerTest {

    public static void main(String[] args) throws IOException {

        VirtualLamp lamp = new VirtualLamp();
        HueLampController controller = new HueLampController(lamp);
        TrafficSignal signal = new TrafficSignal();

        signal.turnRed();
        controller.updateSignal(signal);
        System.out.println("RED: " + lamp.getColor());

        signal.turnYellow();
        controller.updateSignal(signal);
        System.out.println("YELLOW: " + lamp.getColor());

        signal.turnRedYellow();
        controller.updateSignal(signal);
        System.out.println("RED_YELLOW: " + lamp.getColor());

        signal.turnGreen();
        controller.updateSignal(signal);
        System.out.println("GREEN: " + lamp.getColor());

        signal.turnOff();
        controller.updateSignal(signal);
        System.out.println("OFF: " + lamp.getState());
    }
}
