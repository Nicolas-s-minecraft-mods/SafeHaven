package io.github.nicolasgoyon.safehaven.function;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SpawnRulesTest {
    @Test
    void stopsTheNaturalSpawnsOfMonsters() {
        assertTrue(SpawnRules.blocks(MobCategory.MONSTER, EntitySpawnReason.NATURAL, false));
    }

    @Test
    void stopsTheMonstersAtTheGenerationOfAChunk() {
        assertTrue(SpawnRules.blocks(MobCategory.MONSTER, EntitySpawnReason.CHUNK_GENERATION, false));
    }

    @Test
    void stopsTheSpawnersOnlyWithTheOption() {
        assertFalse(SpawnRules.blocks(MobCategory.MONSTER, EntitySpawnReason.SPAWNER, false));
        assertTrue(SpawnRules.blocks(MobCategory.MONSTER, EntitySpawnReason.SPAWNER, true));
    }

    @Test
    void stopsTheTrialSpawnersOnlyWithTheOption() {
        assertFalse(SpawnRules.blocks(MobCategory.MONSTER, EntitySpawnReason.TRIAL_SPAWNER, false));
        assertTrue(SpawnRules.blocks(MobCategory.MONSTER, EntitySpawnReason.TRIAL_SPAWNER, true));
    }

    @ParameterizedTest
    @EnumSource(
            value = EntitySpawnReason.class,
            names = {"EVENT", "PATROL", "SPAWN_ITEM_USE", "COMMAND", "DISPENSER", "BUCKET", "TRIGGERED"})
    void doesNotStopTheRaidsAndTheSpawnsThatAPlayerStarts(EntitySpawnReason type) {
        assertFalse(SpawnRules.blocks(MobCategory.MONSTER, type, true), type.name());
        assertFalse(SpawnRules.blocks(MobCategory.MONSTER, type, false), type.name());
    }

    @ParameterizedTest
    @EnumSource(
            value = EntitySpawnReason.class,
            names = {"NATURAL", "CHUNK_GENERATION", "SPAWNER", "TRIAL_SPAWNER"},
            mode = EnumSource.Mode.EXCLUDE)
    void doesNotStopTheOtherSpawnsOfMonsters(EntitySpawnReason type) {
        assertFalse(SpawnRules.blocks(MobCategory.MONSTER, type, true), type.name());
    }

    @ParameterizedTest
    @EnumSource(value = MobCategory.class, names = "MONSTER", mode = EnumSource.Mode.EXCLUDE)
    void doesNotStopTheMobsThatAreNotHostile(MobCategory category) {
        for (EntitySpawnReason type : EntitySpawnReason.values()) {
            assertFalse(SpawnRules.blocks(category, type, true), category.name() + " " + type.name());
        }
    }
}
