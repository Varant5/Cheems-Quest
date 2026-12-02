package com.cheemsquest.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DungeonRepository extends JpaRepository<Dungeon, String> {

    List<Dungeon> findAllByOrderByRequiredLevelAscCodeAsc();
}
