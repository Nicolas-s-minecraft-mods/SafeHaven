package io.github.nicolasgoyon.safehaven.cost;

import io.github.nicolasgoyon.safehaven.registry.ModRegistries;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * The item capability of a beacon: one slot for the stock of the consumable. Hoppers and the pipes of other mods can
 * put consumable items into the stock, from all the sides. They cannot take items out.
 */
public final class StockItemHandler extends ItemStackResourceHandler {
    private final BeaconBlockEntity beacon;
    private final Predicate<ItemStack> consumable;

    /**
     * Makes the item handler of a beacon. The handler accepts the items of the tag {@link ModTags#CONSUMABLES}.
     *
     * @param beacon the beacon
     */
    public StockItemHandler(BeaconBlockEntity beacon) {
        this(beacon, stack -> stack.is(ModTags.CONSUMABLES));
    }

    /**
     * Makes the item handler of a beacon with a rule for the consumable items. The unit tests use this constructor.
     *
     * @param beacon the beacon
     * @param consumable true for an item that the stock accepts
     */
    StockItemHandler(BeaconBlockEntity beacon, Predicate<ItemStack> consumable) {
        this.beacon = beacon;
        this.consumable = consumable;
    }

    /**
     * Registers the item capability of the beacons.
     *
     * @param modEventBus the event bus of the mod
     */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterCapabilitiesEvent.class, event -> event.registerBlockEntity(
                Capabilities.Item.BLOCK, BlockEntityType.BEACON, (beacon, side) -> new StockItemHandler(beacon)));
    }

    @Override
    protected ItemStack getStack() {
        return BeaconStock.stock(beacon);
    }

    @Override
    protected void setStack(ItemStack stack) {
        beacon.setData(ModRegistries.BEACON_STOCK, stack);
    }

    @Override
    protected void onRootCommit(ItemStack originalState) {
        BeaconStock.setChanged(beacon);
    }

    /** Gives no item: a hopper or a pipe cannot take the stock out of a beacon. */
    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return 0;
    }

    @Override
    protected int getCapacity(ItemResource resource) {
        return Math.min(CostRules.STACK_SIZE, super.getCapacity(resource));
    }

    @Override
    protected boolean isValid(ItemResource resource) {
        return consumable.test(resource.toStack());
    }
}
