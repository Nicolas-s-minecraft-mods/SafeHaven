package io.github.nicolasgoyon.safehaven.gametest;

import io.github.nicolasgoyon.safehaven.SafeHaven;
import io.github.nicolasgoyon.safehaven.api.SafeHavenApi;
import io.github.nicolasgoyon.safehaven.function.ModFunctions;
import io.github.nicolasgoyon.safehaven.registry.ModRegistries;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** In-game tests of the slots and of the minimum pyramid levels of the powers of a mod. */
@GameTestHolder(SafeHaven.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PowerSlotGameTests {
    private static final int TIMEOUT = 300;

    private PowerSlotGameTests() {
    }

    private static boolean isActive(ServerLevel level, BlockPos beacon) {
        return SafeHavenApi.activeBeacons(level).stream().anyMatch(active -> active.pos().equals(beacon));
    }

    /** A power with the minimum pyramid level 2 is not active at level 1. It starts when the pyramid gets level 2. */
    @GameTest(template = "beacon", timeoutTicks = TIMEOUT, batch = "safehaven_power_level")
    public static void powerNeedsItsMinimumLevel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        SafeHavenApi.setFunction(level, beacon, TestFunctions.LEVEL_TWO);
        helper.startSequence()
                .thenExecuteAfter(100, () -> {
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon).isPresent(), "The beacon must keep the power");
                    helper.assertFalse(isActive(level, beacon), "The power must not be active at level 1");
                    BeaconTestSupport.addLayer(helper, 2);
                })
                .thenWaitUntil(() -> helper.assertTrue(isActive(level, beacon), "The power must start at level 2"))
                .thenExecute(() -> BeaconTestSupport.removeBeacon(helper))
                .thenSucceed();
    }

    /** With a primary power of a mod and no vanilla primary power, a beacon of level 4 gives Regeneration. */
    @GameTest(template = "beacon", timeoutTicks = TIMEOUT, batch = "safehaven_power_regeneration")
    public static void regenerationStaysWithAPrimaryPowerOfAMod(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 4);
        SafeHavenApi.setFunction(level, beacon, ModFunctions.NO_HOSTILE_SPAWNS.getKey());
        BeaconBlockEntity entity = BeaconTestSupport.beaconEntity(helper);
        HolderLookup.Provider registries = level.registryAccess();
        CompoundTag tag = entity.saveWithoutMetadata(registries);
        tag.remove("primary_effect");
        tag.putString("secondary_effect", "minecraft:regeneration");
        entity.loadWithComponents(tag, registries);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(beacon.getX() + 3.5, beacon.getY(), beacon.getZ() + 0.5, 0.0F, 0.0F);
        player.setNoGravity(true);
        level.addFreshEntity(player);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(
                        player.hasEffect(MobEffects.REGENERATION), "The player must get Regeneration"))
                .thenExecute(() -> {
                    helper.assertFalse(player.hasEffect(MobEffects.MOVEMENT_SPEED), "No vanilla primary power");
                    helper.assertTrue(isActive(level, beacon), "The power of the mod must be active");
                    player.discard();
                    BeaconTestSupport.removeBeacon(helper);
                })
                .thenSucceed();
    }

    /** A beacon of a world of the version 0.27.0 keeps its function as its power. */
    @GameTest(template = "beacon", timeoutTicks = 40)
    public static void beaconOfAnOlderWorldKeepsItsFunctionAsItsPower(GameTestHelper helper) {
        BeaconTestSupport.buildBeaconWithNoStock(helper, 1);
        BeaconBlockEntity beacon = BeaconTestSupport.beaconEntity(helper);
        ServerLevel level = helper.getLevel();
        CompoundTag tag = beacon.saveWithoutMetadata(level.registryAccess());
        CompoundTag attachments = new CompoundTag();
        attachments.put("safehaven:function", StringTag.valueOf("safehaven:no_hostile_spawns"));
        tag.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, attachments);
        beacon.loadWithComponents(tag, level.registryAccess());
        helper.assertValueEqual(
                beacon.getExistingData(ModRegistries.BEACON_FUNCTION).orElse(null),
                ModFunctions.NO_HOSTILE_SPAWNS.getId(),
                "power of the beacon");
        helper.assertValueEqual(
                List.of(ModRegistries.FUNCTIONS.get(ModFunctions.NO_HOSTILE_SPAWNS.getKey()).slot().name()),
                List.of("PRIMARY"),
                "slot of the power");
        BeaconTestSupport.removeBeacon(helper);
        helper.succeed();
    }
}
