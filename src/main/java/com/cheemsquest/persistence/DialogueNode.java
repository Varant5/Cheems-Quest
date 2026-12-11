package com.cheemsquest.persistence;

import com.cheemsquest.engine.quest.QuestCondition;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dialogue_node")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DialogueNode {

    @Id
    private String code;

    @Column(name = "npc_code", nullable = false)
    private String npcCode;

    @Column(name = "entry_order")
    private Integer entryOrder;

    @Column(name = "quest_code")
    private String questCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "quest_state", length = 16)
    private QuestCondition questState;

    @ElementCollection
    @CollectionTable(name = "dialogue_line", joinColumns = @JoinColumn(name = "node_code"))
    @OrderColumn(name = "position")
    @Column(name = "text", nullable = false)
    private List<String> lines = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "dialogue_choice", joinColumns = @JoinColumn(name = "node_code"))
    @OrderColumn(name = "position")
    private List<DialogueChoice> choices = new ArrayList<>();
}
