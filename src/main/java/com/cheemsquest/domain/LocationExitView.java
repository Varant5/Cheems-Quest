package com.cheemsquest.domain;

import com.cheemsquest.engine.world.Direction;
import com.cheemsquest.persistence.ExitHotspot;

import java.util.List;

public record LocationExitView(Direction direction, String target, String name, boolean discovered,
                               List<String> requirements, Position position) {

    public record Position(double x, double y) {

        static Position from(ExitHotspot hotspot) {
            return new Position(hotspot.getX().doubleValue(), hotspot.getY().doubleValue());
        }
    }
}
