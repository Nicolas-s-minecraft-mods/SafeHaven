package io.github.nicolasgoyon.safehaven.gametest;

import io.github.nicolasgoyon.safehaven.SafeHaven;
import io.github.nicolasgoyon.safehaven.api.BeaconFunction;
import io.github.nicolasgoyon.safehaven.api.SafeHavenApi;
import io.github.nicolasgoyon.safehaven.beacon.VanillaPowers;
import io.github.nicolasgoyon.safehaven.config.SafeHavenConfig;
import io.github.nicolasgoyon.safehaven.function.ChunkRules;
import io.github.nicolasgoyon.safehaven.function.LoadedChunks;
import io.github.nicolasgoyon.safehaven.function.ModFunctions;
import io.github.nicolasgoyon.safehaven.menu.BeaconMenuFunctions;
import io.github.nicolasgoyon.safehaven.menu.FunctionButtons;
import io.github.nicolasgoyon.safehaven.menu.FunctionList;
import io.github.nicolasgoyon.safehaven.menu.PowerChoice;
import io.github.nicolasgoyon.safehaven.registry.ModRegistries;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-game tests of the part of the mod in the vanilla beacon menu: the selection of one power of a mod with the
 * confirmation, the rule of the slots, the state and the cost.
 */
@GameTestHolder(SafeHaven.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FunctionScreenGameTests {
    private static final int TIMEOUT = 300;

    private FunctionScreenGameTests() {
    }

    private static int buttonOf(ResourceKey<BeaconFunction> function) {
        return FunctionButtons.buttonOf(FunctionList.sorted().indexOf(function));
    }

    /** Confirms the choice, as the button "Done" of the screen. The menu has no payment item. */
    private static void confirm(BeaconMenu menu, @Nullable Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary) {
        menu.updateEffects(Optional.ofNullable(primary), Optional.ofNullable(secondary));
    }

    private static Player playerAt(GameTestHelper helper, BlockPos relative) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pos = helper.absolutePos(relative);
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        return player;
    }

    /** The menu gives the loaded chunks of the beacon and of the server, and the limit of the server. */
    @GameTest(template = "beacon", timeoutTicks = TIMEOUT, batch = "safehaven_screen_chunks")
    public static void menuShowsTheLoadedChunks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu beaconMenu = BeaconTestSupport.openMenu(helper, player);
        BeaconMenuFunctions menu = BeaconMenuFunctions.of(beaconMenu);
        SafeHavenConfig.Server config = SafeHavenConfig.SERVER;
        int before = config.maxLoadedChunks();
        int area = ChunkRules.areaChunks(beacon.getX(), beacon.getZ(), config.radius(1)).size();
        helper.assertFalse(menu.hasLoadedChunks(), "No function: the screen shows no chunks");
        SafeHavenApi.setFunction(level, beacon, ModFunctions.LOADED_CHUNKS.getKey());
        helper.assertTrue(menu.hasLoadedChunks(), "The function is \"loaded chunks\"");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(menu.loadedChunks() == area, "The beacon must load its area"))
                .thenExecute(() -> {
                    helper.assertTrue(menu.areaChunks() == area, "The menu gives the chunks of the area");
                    helper.assertTrue(
                            menu.serverChunks() == LoadedChunks.totalLoadedChunks(level),
                            "The menu gives the chunks of the server");
                    helper.assertTrue(menu.serverLimit() == before, "The menu gives the limit");
                    config.setMaxLoadedChunks(100_000);
                    helper.assertTrue(menu.serverLimit() == 100_000, "The menu gives a limit above 32767");
                    config.setMaxLoadedChunks(before);
                    BeaconTestSupport.removeBeacon(helper);
                    helper.assertTrue(menu.loadedChunks() == 0, "A removed beacon loads no chunk");
                    helper.assertTrue(menu.areaChunks() == 0, "A removed beacon has no area");
                })
                .thenSucceed();
    }

    /**
     * A click on a power keeps the choice until the confirmation. The confirmation needs no payment. A new selection
     * replaces the power. The button "none" removes it.
     */
    @GameTest(template = "beacon", batch = "safehaven_screen_select")
    public static void clickAndConfirmSelectOnePower(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu beaconMenu = BeaconTestSupport.openMenu(helper, player);
        BeaconMenuFunctions menu = BeaconMenuFunctions.of(beaconMenu);
        helper.assertTrue(menu.functionIndex() == -1, "No function at the start");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(beaconMenu.getLevels() == 1, "The pyramid level must be 1"))
                .thenExecute(() -> {
                    helper.assertTrue(
                            beaconMenu.clickMenuButton(player, buttonOf(ModFunctions.NO_HOSTILE_SPAWNS.getKey())),
                            "Click");
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon).isEmpty(), "The click alone changes nothing");
                    helper.assertFalse(beaconMenu.hasPayment(), "The menu has no payment item");
                    confirm(beaconMenu, null, null);
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon)
                                    .equals(Optional.of(ModFunctions.NO_HOSTILE_SPAWNS.getKey())),
                            "The confirmation with no ingot selects the power");
                    helper.assertTrue(
                            menu.functionIndex()
                                    == FunctionList.sorted().indexOf(ModFunctions.NO_HOSTILE_SPAWNS.getKey()),
                            "The menu shows the power");

                    beaconMenu.clickMenuButton(player, buttonOf(ModFunctions.LOADED_CHUNKS.getKey()));
                    confirm(beaconMenu, null, null);
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon)
                                    .equals(Optional.of(ModFunctions.LOADED_CHUNKS.getKey())),
                            "A new selection replaces the power");

                    beaconMenu.clickMenuButton(player, FunctionButtons.NONE);
                    confirm(beaconMenu, MobEffects.MOVEMENT_SPEED, null);
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon).isEmpty(), "The button none removes the power");
                    helper.assertTrue(menu.functionIndex() == -1, "The menu shows no power");
                    helper.assertTrue(
                            MobEffects.MOVEMENT_SPEED.equals(beaconMenu.getPrimaryEffect()),
                            "With no power of a mod, the vanilla primary power applies with no payment");
                    helper.assertTrue(
                            menu.ticksPerItem() == SafeHavenConfig.SERVER.ticksPerItem(), "The menu gives the cost");
                    BeaconTestSupport.removeBeacon(helper);
                })
                .thenSucceed();
    }

    /**
     * The path of the beacon screen: the screen keeps the choice in a {@link PowerChoice}, then the button "Done" sends
     * the button of the power and the vanilla powers of the choice. A beacon with Speed gets "no hostile spawns" with no
     * payment, and loses Speed.
     */
    @GameTest(template = "beacon", timeoutTicks = TIMEOUT, batch = "safehaven_screen_done")
    public static void screenChoiceAppliesAModPower(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu beaconMenu = BeaconTestSupport.openMenu(helper, player);
        PowerChoice<Holder<MobEffect>, ResourceKey<BeaconFunction>> choice =
                new PowerChoice<>(key -> Objects.requireNonNull(ModRegistries.FUNCTIONS.get(key)).slot());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(beaconMenu.getLevels() == 1, "The pyramid level must be 1"))
                .thenExecute(() -> {
                    confirm(beaconMenu, MobEffects.MOVEMENT_SPEED, null);
                    choice.follow(beaconMenu.getPrimaryEffect(), beaconMenu.getSecondaryEffect(), null);
                    choice.markShown();
                    choice.choosePower(ModFunctions.NO_HOSTILE_SPAWNS.getKey());
                    choice.markShown();
                    choice.readVanilla(choice.primary(), choice.secondary());
                    helper.assertTrue(
                            ModFunctions.NO_HOSTILE_SPAWNS.getKey().equals(choice.power()), "The choice keeps the power");
                    helper.assertTrue(
                            PowerChoice.canConfirm(
                                    beaconMenu.getLevels(),
                                    VanillaPowers.primaryRow(choice.primary()),
                                    VanillaPowers.secondaryKind(choice.primary(), choice.secondary()),
                                    choice.powerSlot(),
                                    1,
                                    choice.removesPowers(
                                            beaconMenu.getPrimaryEffect(), beaconMenu.getSecondaryEffect(), null)),
                            "The button Done is active");
                    helper.assertFalse(beaconMenu.hasPayment(), "The menu has no payment item");
                    beaconMenu.clickMenuButton(player, buttonOf(Objects.requireNonNull(choice.power())));
                    confirm(beaconMenu, choice.primary(), choice.secondary());
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon)
                                    .equals(Optional.of(ModFunctions.NO_HOSTILE_SPAWNS.getKey())),
                            "The beacon has the power of the mod");
                    helper.assertTrue(beaconMenu.getPrimaryEffect() == null, "The beacon has no Speed");
                    BeaconTestSupport.removeBeacon(helper);
                })
                .thenSucceed();
    }

    /** A primary power of a mod takes the place of the vanilla primary power: no Speed with "no hostile spawns". */
    @GameTest(template = "beacon", batch = "safehaven_screen_primary")
    public static void primaryPowerOfAModReplacesTheVanillaPrimaryPower(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu beaconMenu = BeaconTestSupport.openMenu(helper, player);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(beaconMenu.getLevels() == 1, "The pyramid level must be 1"))
                .thenExecute(() -> {
                    confirm(beaconMenu, MobEffects.MOVEMENT_SPEED, null);
                    helper.assertTrue(
                            MobEffects.MOVEMENT_SPEED.equals(beaconMenu.getPrimaryEffect()), "Speed is the primary");
                    beaconMenu.clickMenuButton(player, buttonOf(ModFunctions.NO_HOSTILE_SPAWNS.getKey()));
                    confirm(beaconMenu, MobEffects.MOVEMENT_SPEED, null);
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon)
                                    .equals(Optional.of(ModFunctions.NO_HOSTILE_SPAWNS.getKey())),
                            "The power of the mod is the primary power");
                    helper.assertTrue(beaconMenu.getPrimaryEffect() == null, "The beacon has no Speed");
                    confirm(beaconMenu, MobEffects.DAMAGE_BOOST, null);
                    helper.assertTrue(
                            beaconMenu.getPrimaryEffect() == null, "Strength needs the level 3: the server refuses it");
                    BeaconTestSupport.removeBeacon(helper);
                })
                .thenSucceed();
    }

    /** A secondary power of a mod needs the level 4. It takes the place of the vanilla secondary power. */
    @GameTest(template = "beacon", timeoutTicks = TIMEOUT, batch = "safehaven_screen_secondary")
    public static void secondaryPowerOfAModNeedsLevelFour(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu beaconMenu = BeaconTestSupport.openMenu(helper, player);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(beaconMenu.getLevels() == 1, "The pyramid level must be 1"))
                .thenExecute(() -> {
                    beaconMenu.clickMenuButton(player, buttonOf(TestFunctions.SECONDARY));
                    confirm(beaconMenu, MobEffects.MOVEMENT_SPEED, null);
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon).isEmpty(), "Level 1: the server refuses it");
                    helper.assertTrue(
                            MobEffects.MOVEMENT_SPEED.equals(beaconMenu.getPrimaryEffect()), "Speed stays");
                    for (int layer = 2; layer <= 4; layer++) {
                        BeaconTestSupport.addLayer(helper, layer);
                    }
                })
                .thenWaitUntil(() -> helper.assertTrue(beaconMenu.getLevels() == 4, "The pyramid level must be 4"))
                .thenExecute(() -> {
                    beaconMenu.clickMenuButton(player, buttonOf(TestFunctions.SECONDARY));
                    confirm(beaconMenu, MobEffects.MOVEMENT_SPEED, MobEffects.REGENERATION);
                    helper.assertTrue(
                            SafeHavenApi.getFunction(level, beacon).equals(Optional.of(TestFunctions.SECONDARY)),
                            "Level 4: the secondary power of the mod applies");
                    helper.assertTrue(
                            MobEffects.MOVEMENT_SPEED.equals(beaconMenu.getPrimaryEffect()), "Speed stays primary");
                    helper.assertTrue(beaconMenu.getSecondaryEffect() == null, "No Regeneration");
                    BeaconTestSupport.removeBeacon(helper);
                })
                .thenSucceed();
    }

    /** A button that is not in the list changes nothing. */
    @GameTest(template = "beacon", batch = "safehaven_screen_invalid")
    public static void invalidButtonChangesNothing(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        SafeHavenApi.setFunction(level, beacon, ModFunctions.NO_HOSTILE_SPAWNS.getKey());
        BeaconMenu beaconMenu = BeaconTestSupport.openMenu(helper, player);
        BeaconMenuFunctions menu = BeaconMenuFunctions.of(beaconMenu);
        int outside = FunctionButtons.buttonOf(FunctionList.sorted().size());
        helper.assertFalse(beaconMenu.clickMenuButton(player, outside), "The server refuses the button");
        helper.assertFalse(beaconMenu.clickMenuButton(player, -5), "The server refuses a negative button");
        helper.assertTrue(
                SafeHavenApi.getFunction(level, beacon).equals(Optional.of(ModFunctions.NO_HOSTILE_SPAWNS.getKey())),
                "The beacon keeps its function");
        helper.assertTrue(
                menu.functionIndex() == FunctionList.sorted().indexOf(ModFunctions.NO_HOSTILE_SPAWNS.getKey()),
                "The menu shows the function");
        BeaconTestSupport.removeBeacon(helper);
        helper.succeed();
    }

    /** The menu shows the state of the function: active with a pyramid and a free beam, not active with no pyramid. */
    @GameTest(template = "beacon", timeoutTicks = TIMEOUT, batch = "safehaven_screen_state")
    public static void menuShowsTheState(GameTestHelper helper) {
        BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu beaconMenu = BeaconTestSupport.openMenu(helper, player);
        BeaconMenuFunctions menu = BeaconMenuFunctions.of(beaconMenu);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(beaconMenu.getLevels() == 1, "The pyramid level must be 1"))
                .thenExecute(() -> {
                    beaconMenu.clickMenuButton(player, buttonOf(TestFunctions.TEST));
                    confirm(beaconMenu, null, null);
                })
                .thenWaitUntil(() -> helper.assertTrue(menu.isActive(), "The function must be active"))
                .thenExecute(() -> helper.setBlock(BeaconTestSupport.BEACON.above(), Blocks.STONE))
                .thenWaitUntil(() -> helper.assertFalse(menu.isActive(), "A blocked beam: not active"))
                .thenExecute(() -> BeaconTestSupport.removeBeacon(helper))
                .thenSucceed();
    }

    /** The menu closes when the beacon is removed or when the player is far. */
    @GameTest(template = "beacon", batch = "safehaven_screen_valid")
    public static void menuNeedsTheBeaconNear(GameTestHelper helper) {
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player near = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu menu = BeaconTestSupport.openMenu(helper, near);
        helper.assertTrue(menu.stillValid(near), "A player near the beacon");
        Player far = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        far.setPos(beacon.getX() + 20.5, beacon.getY(), beacon.getZ() + 0.5);
        helper.assertFalse(menu.stillValid(far), "A player far from the beacon");
        BeaconTestSupport.removeBeacon(helper);
        helper.assertFalse(menu.stillValid(near), "No beacon: the menu closes");
        helper.succeed();
    }

    /**
     * The beacon menu has the stock slot in place of the payment slot, then the inventory at its vanilla indexes. The
     * menu of the client has the same slots and data slots as the menu of the server, so the game can synchronize them.
     */
    @GameTest(template = "beacon", batch = "safehaven_screen_slots")
    public static void beaconMenuHasTheStockSlot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos beacon = BeaconTestSupport.buildBeacon(helper, 1);
        Player player = playerAt(helper, BeaconTestSupport.BEACON.east(2));
        BeaconMenu server = BeaconTestSupport.openMenu(helper, player);
        BeaconMenu client = new BeaconMenu(1, player.getInventory());
        helper.assertTrue(server.slots.size() == BeaconMenuFunctions.INVENTORY_END, "37 slots on the server");
        helper.assertTrue(client.slots.size() == server.slots.size(), "The client has the same slots");
        helper.assertTrue(
                server.getSlot(BeaconMenuFunctions.STOCK_SLOT) == BeaconMenuFunctions.of(server).stockSlot(),
                "The slot 0 is the stock slot");
        helper.assertFalse(server.getSlot(0).mayPlace(new ItemStack(Items.IRON_INGOT)), "Slot 0 takes no ingot");
        helper.assertTrue(server.getSlot(0).mayPlace(new ItemStack(Items.AMETHYST_SHARD)), "Slot 0 takes the stock");
        helper.assertTrue(
                client.getSlot(0).x == server.getSlot(0).x && client.getSlot(0).y == server.getSlot(0).y,
                "The stock slot has the same position on the client");
        helper.assertTrue(
                server.getSlot(BeaconMenuFunctions.INVENTORY_START).container == player.getInventory()
                        && server.getSlot(BeaconMenuFunctions.INVENTORY_END - 1).container == player.getInventory(),
                "The slots 1 to 36 are the inventory of the player");
        helper.assertTrue(
                BeaconMenuFunctions.of(client).data().getCount() == BeaconMenuFunctions.of(server).data().getCount(),
                "The client has the same data slots");
        SafeHavenApi.setFunction(level, beacon, ModFunctions.NO_HOSTILE_SPAWNS.getKey());
        int index = FunctionList.sorted().indexOf(ModFunctions.NO_HOSTILE_SPAWNS.getKey());
        helper.assertTrue(BeaconMenuFunctions.of(server).functionIndex() == index, "The server menu gives the function");
        BeaconTestSupport.removeBeacon(helper);
        helper.succeed();
    }
}
