package com.cheemsquest.persistence;

import com.cheemsquest.engine.dungeon.RunStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DungeonRunRepository extends JpaRepository<DungeonRun, UUID> {

    Optional<DungeonRun> findByCharacterIdAndStatus(UUID characterId, RunStatus status);
}
