package io.github.nicolasgoyon.safehaven.mixin;

import io.github.nicolasgoyon.safehaven.cost.BeaconStock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BeaconBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** Gives a comparator signal from the level of the stock of a beacon. */
@Mixin(BeaconBlock.class)
public abstract class BeaconBlockMixin extends BaseEntityBlock {
    protected BeaconBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof BeaconBlockEntity beacon ? BeaconStock.comparatorSignal(beacon) : 0;
    }
}
