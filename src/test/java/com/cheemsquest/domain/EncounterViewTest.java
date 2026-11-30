package com.cheemsquest.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EncounterViewTest {

    @Test
    void uniqueEnemyNamesStayAsTheyAre() {
        assertThat(EncounterView.labels(List.of("Wild Karen Doge", "Neighbor's Lil Doge")))
                .containsExactly("Wild Karen Doge", "Neighbor's Lil Doge");
    }

    @Test
    void duplicateEnemyNamesGetLetters() {
        assertThat(EncounterView.labels(List.of("Wild Karen Doge", "Neighbor's Lil Doge", "Wild Karen Doge")))
                .containsExactly("Wild Karen Doge A", "Neighbor's Lil Doge", "Wild Karen Doge B");
    }
}
