package com.cheemsquest.domain;

import java.util.List;

public record DialogueView(String npc, String name, String node, String line, List<ChoiceView> choices,
                           boolean ended, List<String> log) {

    public record ChoiceView(int index, String text) {
    }
}
