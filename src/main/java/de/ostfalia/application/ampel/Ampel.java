package de.ostfalia.application.ampel;

public class Ampel {
    private final TrafficSignal trafficSignal = new TrafficSignal();
    private final PedestrianSignal pedestrianSignal = new PedestrianSignal();
    private boolean on = false;

    public void turnOn() {
        on = true;
        trafficSignal.turnGreen();
        pedestrianSignal.turnRed();
    }

    public void turnOff() {
        on = false;
        trafficSignal.turnRed();
        pedestrianSignal.turnRed();
    }

    public void nextPhase() {
        if (!on) {
            return;
        }

        if (trafficSignal.getColor() == SignalColor.GREEN) {
            trafficSignal.turnYellow();
        } else if (trafficSignal.getColor() == SignalColor.YELLOW) {
            trafficSignal.turnRed();
            pedestrianSignal.turnGreen();
        } else {
            pedestrianSignal.turnRed();
            trafficSignal.turnGreen();
        }
    }

    public void requestPedestrianCrossing() {
        if (on) {
            trafficSignal.turnRed();
            pedestrianSignal.turnGreen();
        }
    }

    public TrafficSignal getTrafficSignal() {
        return trafficSignal;
    }

    public PedestrianSignal getPedestrianSignal() {
        return pedestrianSignal;
    }

    public boolean isOn() {
        return on;
    }
}