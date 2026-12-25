package io.github.nicolasgoyon.safehaven.mixin;

import io.github.nicolasgoyon.safehaven.beacon.BeaconLoadRules;
import io.github.nicolasgoyon.safehaven.beacon.BeaconLoadState;
import io.github.nicolasgoyon.safehaven.beacon.BeaconTracker;
import io.github.nicolasgoyon.safehaven.beacon.BeamBeacons;
import io.github.nicolasgoyon.safehaven.cost.BeaconStock;
import io.github.nicolasgoyon.safehaven.cost.LowStockWarnings;
import io.github.nicolasgoyon.safehaven.registry.LegacyIds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the load state of a beacon (see {@link BeaconLoadRules}). After the tick of the beacon, at the interval of the
 * vanilla powers, it updates the record and the stock of the beacon, and the list of the beacons that show the dome. When
 * a player, an explosion or a command removes the beacon, the beacon drops its stock and leaves this list. The beacon also
 * reads the attachments of the saved worlds (see {@link LegacyIds#wrapAttachments}).
 */
// Mixin calls the injected method. The parameters must be the same as the parameters of the target method.
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin extends BlockEntity implements BeaconLoadState {
    @Shadow
    private int lastCheckY;

    @Unique
    private int safehaven$loadState = BeaconLoadRules.LOADED;

    protected BeaconBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int safehaven$loadState() {
        return safehaven$loadState;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel serverLevel) {
            BeaconStock.drop(serverLevel, (BeaconBlockEntity) (Object) this);
            BeamBeacons.remove(serverLevel, pos);
            LowStockWarnings.remove(serverLevel, pos);
        }
    }

    @ModifyArg(
            method = "loadAdditional",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadAdditional("
                            + "Lnet/minecraft/world/level/storage/ValueInput;)V"))
    private ValueInput safehaven$wrapAttachments(ValueInput input) {
        return LegacyIds.wrapAttachments(input);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private static void safehaven$afterTick(
            Level level, BlockPos pos, BlockState state, BeaconBlockEntity beacon, CallbackInfo info) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        BeaconBlockEntityMixin self = (BeaconBlockEntityMixin) (Object) beacon;
        boolean periodic = level.getGameTime() % BeaconTracker.UPDATE_INTERVAL == 0L;
        // The tick sets this value only at the end of a scan of the beam.
        boolean scanCompleted = self.lastCheckY == level.getMinY() - 1;
        self.safehaven$loadState = BeaconLoadRules.afterTick(self.safehaven$loadState, periodic, scanCompleted);
        if (periodic) {
            BeaconTracker.update(serverLevel, beacon, true);
            if (self.safehaven$loadState == BeaconLoadRules.READY) {
                BeamBeacons.update(serverLevel, beacon);
            }
        }
    }
}
