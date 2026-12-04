package com.cheemsquest.domain;

import com.cheemsquest.persistence.ScenePoint;

public record ScenePosition(double x, double y) {

    static ScenePosition from(ScenePoint point) {
        return new ScenePosition(point.getX().doubleValue(), point.getY().doubleValue());
    }
}
