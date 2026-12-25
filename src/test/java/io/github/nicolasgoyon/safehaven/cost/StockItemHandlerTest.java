package io.github.nicolasgoyon.safehaven.cost;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.nicolasgoyon.safehaven.testing.TestComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StockItemHandlerTest {
    private BeaconBlockEntity beacon;
    private StockItemHandler handler;

    @BeforeAll
    static void bindComponents() {
        TestComponents.bind();
    }

    @BeforeEach
    void makeBeacon() {
        beacon = new BeaconBlockEntity(BlockPos.ZERO, Blocks.BEACON.defaultBlockState());
        handler = new StockItemHandler(
                beacon, stack -> stack.is(Items.QUARTZ) || stack.is(Items.AMETHYST_SHARD));
    }

    /** Inserts items in a transaction, and gives the number of items that the stock accepts. */
    private int insert(Item item, int amount, boolean commit) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler.insert(0, ItemResource.of(item), amount, transaction);
            if (commit) {
                transaction.commit();
            }
            return inserted;
        }
    }

    @Test
    void consumableGoesIntoAnEmptyStock() {
        assertEquals(5, insert(Items.QUARTZ, 5, true));
        assertEquals(5, BeaconStock.stock(beacon).getCount());
        assertTrue(BeaconStock.stock(beacon).is(Items.QUARTZ));
    }

    @Test
    void transactionWithNoCommitChangesNothing() {
        BeaconStock.setStock(beacon, new ItemStack(Items.QUARTZ, 7));
        assertEquals(5, insert(Items.QUARTZ, 5, false));
        assertEquals(7, BeaconStock.stock(beacon).getCount());
    }

    @Test
    void stockHoldsOneStackOfOneItem() {
        BeaconStock.setStock(beacon, new ItemStack(Items.QUARTZ, 60));
        assertEquals(4, insert(Items.QUARTZ, 10, true));
        assertEquals(64, BeaconStock.stock(beacon).getCount());

        BeaconStock.setStock(beacon, new ItemStack(Items.QUARTZ, 1));
        assertEquals(0, insert(Items.AMETHYST_SHARD, 3, true), "A second item type stays out");
        assertEquals(1, BeaconStock.stock(beacon).getCount());
    }

    @Test
    void otherItemsStayOut() {
        assertEquals(0, insert(Items.DIRT, 4, true));
        assertFalse(handler.isValid(0, ItemResource.of(Items.DIRT)));
        assertTrue(BeaconStock.stock(beacon).isEmpty());
    }

    @Test
    void nothingComesOut() {
        BeaconStock.setStock(beacon, new ItemStack(Items.QUARTZ, 20));
        try (Transaction transaction = Transaction.openRoot()) {
            assertEquals(0, handler.extract(0, ItemResource.of(Items.QUARTZ), 64, transaction));
            transaction.commit();
        }
        assertEquals(20, BeaconStock.stock(beacon).getCount());
        assertEquals(1, handler.size());
        assertEquals(20, handler.getAmountAsInt(0));
    }
}
