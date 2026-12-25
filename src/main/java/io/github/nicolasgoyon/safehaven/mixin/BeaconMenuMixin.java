package io.github.nicolasgoyon.safehaven.mixin;

import io.github.nicolasgoyon.safehaven.api.BeaconFunction;
import io.github.nicolasgoyon.safehaven.beacon.BeaconTracker;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule;
import io.github.nicolasgoyon.safehaven.beacon.VanillaPowers;
import io.github.nicolasgoyon.safehaven.menu.BeaconFunctionsHolder;
import io.github.nicolasgoyon.safehaven.menu.BeaconMenuFunctions;
import io.github.nicolasgoyon.safehaven.registry.ModRegistries;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds the part of the mod to the vanilla beacon menu (see {@link BeaconMenuFunctions}):
 *
 * <ul>
 *   <li>the stock slot in place of the payment slot (index 0),
 *   <li>the data slots after the vanilla data slots,
 *   <li>the choice of the power of a mod,
 *   <li>the confirmation of the powers with no payment, with the rule of {@link PowerSelectionRule},
 *   <li>the shift click into the stock slot and out of it.
 * </ul>
 */
// Mixin calls the injected methods. The parameters must be the same as the parameters of the target methods.
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
@Mixin(BeaconMenu.class)
public abstract class BeaconMenuMixin extends AbstractContainerMenu implements BeaconFunctionsHolder {
    @Unique
    private BeaconMenuFunctions safehaven$functions;

    @Shadow
    @Final
    private ContainerData beaconData;

    protected BeaconMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Override
    public BeaconMenuFunctions safehaven$functions() {
        return safehaven$functions;
    }

    @Inject(
            method = "<init>(ILnet/minecraft/world/Container;Lnet/minecraft/world/inventory/ContainerData;"
                    + "Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("TAIL"))
    private void safehaven$addFunctions(
            int containerId, Container container, ContainerData beaconData, ContainerLevelAccess access,
            CallbackInfo info) {
        safehaven$functions = BeaconMenuFunctions.create(access);
        slots.set(BeaconMenuFunctions.STOCK_SLOT, safehaven$functions.stockSlot());
        addDataSlots(safehaven$functions.data());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return safehaven$functions.clickButton(id);
    }

    /**
     * Applies the chosen powers with no payment. The rule of {@link PowerSelectionRule} gives the powers that the beacon
     * keeps: the vanilla primary power, the vanilla secondary power and the power of a mod.
     */
    @Inject(method = "updateEffects", at = @At("HEAD"), cancellable = true)
    private void safehaven$confirmWithNoPayment(
            Optional<Holder<MobEffect>> primaryEffect, Optional<Holder<MobEffect>> secondaryEffect, CallbackInfo info) {
        info.cancel();
        safehaven$functions.access().execute((level, pos) -> {
            if (!(level instanceof ServerLevel serverLevel)) {
                return;
            }
            Holder<MobEffect> primary = primaryEffect.orElse(null);
            Holder<MobEffect> secondary = secondaryEffect.orElse(null);
            Optional<ResourceKey<BeaconFunction>> power =
                    safehaven$functions.chosenPower(BeaconTracker.getFunction(serverLevel, pos));
            BeaconFunction function = power.map(ModRegistries.FUNCTIONS::getValue).orElse(null);
            PowerSelectionRule.Selection selection = PowerSelectionRule.resolve(
                    beaconData.get(0),
                    VanillaPowers.primaryRow(primary),
                    VanillaPowers.secondaryKind(primary, secondary),
                    function == null ? null : function.slot(),
                    function == null ? 1 : function.minPyramidLevel());
            beaconData.set(1, BeaconMenu.encodeEffect(selection.primary() ? primary : null));
            beaconData.set(2, BeaconMenu.encodeEffect(selection.secondary() ? secondary : null));
            BeaconTracker.setFunction(serverLevel, pos, selection.modPower() ? power.orElse(null) : null);
            level.blockEntityChanged(pos);
        });
    }

    /**
     * Moves the stock out of the stock slot, and moves a consumable into the stock slot. For all the other stacks, and
     * when the stock slot is full, the vanilla rule applies.
     */
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void safehaven$quickMoveStock(Player player, int index, CallbackInfoReturnable<ItemStack> info) {
        if (index < 0 || index >= slots.size()) {
            return;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return;
        }
        ItemStack stack = slot.getItem();
        boolean fromStock = index == BeaconMenuFunctions.STOCK_SLOT;
        if (!fromStock && !BeaconMenuFunctions.goesToStock(stack)) {
            return;
        }
        ItemStack before = stack.copy();
        boolean moved = fromStock
                ? moveItemStackTo(stack, BeaconMenuFunctions.INVENTORY_START, BeaconMenuFunctions.INVENTORY_END, true)
                : moveItemStackTo(stack, BeaconMenuFunctions.STOCK_SLOT, BeaconMenuFunctions.STOCK_SLOT + 1, false);
        if (!moved) {
            if (fromStock) {
                info.setReturnValue(ItemStack.EMPTY);
            }
            return;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        info.setReturnValue(before);
    }
}
