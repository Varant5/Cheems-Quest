package com.cheemsquest.domain;

import com.cheemsquest.engine.world.Direction;

import java.util.List;

public record LocationExitView(Direction direction, String target, String name, boolean discovered,
                               List<String> requirements, ScenePosition position) {
}
