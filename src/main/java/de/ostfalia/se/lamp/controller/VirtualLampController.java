package de.ostfalia.se.lamp.controller;

import de.ostfalia.se.lamp.model.VirtualLamp;

public class VirtualLampController extends AbstractLampController {

    public VirtualLampController() {
        super(new VirtualLamp());
    }
}