package com.cheemsquest.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DialogueNodeRepository extends JpaRepository<DialogueNode, String> {

    List<DialogueNode> findByNpcCodeAndEntryOrderNotNullOrderByEntryOrder(String npcCode);
}
