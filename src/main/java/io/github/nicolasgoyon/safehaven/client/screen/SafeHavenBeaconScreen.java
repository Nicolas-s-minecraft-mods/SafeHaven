package io.github.nicolasgoyon.safehaven.client.screen;

import io.github.nicolasgoyon.safehaven.api.BeaconFunction;
import io.github.nicolasgoyon.safehaven.api.PowerSlot;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule;
import io.github.nicolasgoyon.safehaven.beacon.VanillaPowers;
import io.github.nicolasgoyon.safehaven.client.ClientLocale;
import io.github.nicolasgoyon.safehaven.cost.CostRules;
import io.github.nicolasgoyon.safehaven.cost.FuelRules;
import io.github.nicolasgoyon.safehaven.cost.ModTags;
import io.github.nicolasgoyon.safehaven.menu.BeaconMenuFunctions;
import io.github.nicolasgoyon.safehaven.menu.BeaconPanelLayout;
import io.github.nicolasgoyon.safehaven.menu.FunctionButtons;
import io.github.nicolasgoyon.safehaven.menu.FunctionList;
import io.github.nicolasgoyon.safehaven.menu.PowerChoice;
import io.github.nicolasgoyon.safehaven.mixin.BeaconScreenAccessor;
import io.github.nicolasgoyon.safehaven.mixin.ContainerScreenAccessor;
import io.github.nicolasgoyon.safehaven.registry.ModRegistries;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * The beacon screen of the mod: the vanilla beacon screen with the powers of the mods in the vanilla sections and the
 * consumable row (see {@link BeaconPanelLayout}). All the parts are inside the bounds of the screen, so item list mods
 * such as JEI put their lists next to the screen and not on it.
 *
 * <p>The player selects the vanilla powers and the power of a mod, then confirms them with the button "Done". The
 * confirmation needs no payment. The rule of {@link PowerSelectionRule} applies: a power of a mod takes the place of
 * the vanilla power of its slot, and a beacon has one power of a mod.
 */
public final class SafeHavenBeaconScreen extends BeaconScreen {
    private static final String PREFIX = "screen.safehaven.beacon.";
    private static final Identifier TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/beacon.png");
    private static final Identifier CONFIRM_SPRITE = Identifier.withDefaultNamespace("container/beacon/confirm");
    private static final int TEXTURE_SIZE = 256;
    private static final int LABEL_COLOR = 0xFFE0E0E0;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int ACTIVE_COLOR = 0xFF2E7D32;
    private static final int INACTIVE_COLOR = 0xFFA02020;
    private static final int PANEL_GREY = 0xFFC6C6C6;
    private static final Component ELLIPSIS = Component.literal("...");
    private static final Component PRIMARY_LABEL = Component.translatable("block.minecraft.beacon.primary");
    private static final Component SECONDARY_LABEL = Component.translatable("block.minecraft.beacon.secondary");

    /** The column of the texture that the screen stretches in the lower part. */
    private static final int LOWER_FILL_U = BeaconPanelLayout.LOWER_SPLIT - 1;

    private final BeaconMenuFunctions functions;
    private final int extraWidth;
    private final List<ResourceKey<BeaconFunction>> primaryPowers;
    private final List<ResourceKey<BeaconFunction>> secondaryPowers;
    private final List<BeaconStyleButton> powerButtons = new ArrayList<>();
    private final List<ResourceKey<BeaconFunction>> buttonPowers = new ArrayList<>();
    @Nullable
    private BeaconStyleButton confirmButton;

    /** The choice of the player. Before the first choice, it follows the beacon. */
    private final PowerChoice<Holder<MobEffect>, ResourceKey<BeaconFunction>> choice =
            new PowerChoice<>(SafeHavenBeaconScreen::powerSlot);

    public SafeHavenBeaconScreen(BeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.functions = BeaconMenuFunctions.of(menu);
        this.primaryPowers = FunctionList.sorted(PowerSlot.PRIMARY);
        this.secondaryPowers = FunctionList.sorted(PowerSlot.SECONDARY);
        this.extraWidth = BeaconPanelLayout.extraWidth(primaryPowers.size());
        // The mixin adds the interface to the vanilla screen at run time.
        ContainerScreenAccessor size = (ContainerScreenAccessor) (Object) this;
        size.safehaven$setImageWidth(BeaconPanelLayout.width(primaryPowers.size()));
        size.safehaven$setImageHeight(BeaconPanelLayout.HEIGHT);
    }

    /**
     * Puts the beacon screen of the mod in place of the vanilla beacon screen. A subclass of the vanilla screen from
     * another mod stays.
     *
     * @param event the event of the screen
     */
    public static void onScreenOpening(ScreenEvent.Opening event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getNewScreen() instanceof BeaconScreen screen
                && screen.getClass() == BeaconScreen.class
                && minecraft.player != null) {
            event.setNewScreen(
                    new SafeHavenBeaconScreen(screen.getMenu(), minecraft.player.getInventory(), screen.getTitle()));
        }
    }

    @Override
    protected void init() {
        super.init();
        powerButtons.clear();
        buttonPowers.clear();
        for (GuiEventListener child : List.copyOf(children())) {
            if (!(child instanceof AbstractWidget widget)) {
                continue;
            }
            int x = widget.getX() - leftPos;
            int y = widget.getY() - topPos;
            if (x == BeaconPanelLayout.VANILLA_CONFIRM_X && y == BeaconPanelLayout.CONFIRM_Y) {
                // The vanilla button "Done" needs a payment. The button of the mod replaces it.
                removeWidget(widget);
                continue;
            }
            widget.setX(leftPos + BeaconPanelLayout.shiftedX(x, extraWidth));
        }
        confirmButton = addRenderableWidget(BeaconStyleButton.withSprite(
                leftPos + BeaconPanelLayout.shiftedX(BeaconPanelLayout.VANILLA_CONFIRM_X, extraWidth),
                topPos + BeaconPanelLayout.CONFIRM_Y,
                CommonComponents.GUI_DONE,
                CONFIRM_SPRITE,
                this::confirm));
        int primaryShown = Math.min(primaryPowers.size(), BeaconPanelLayout.MAX_PRIMARY_POWERS);
        for (int i = 0; i < primaryShown; i++) {
            addPowerButton(
                    primaryPowers.get(i), BeaconPanelLayout.primaryX(i), BeaconPanelLayout.primaryY(i));
        }
        int secondaryShown = Math.min(secondaryPowers.size(), BeaconPanelLayout.MAX_SECONDARY_POWERS);
        for (int i = 0; i < secondaryShown; i++) {
            addPowerButton(
                    secondaryPowers.get(i),
                    BeaconPanelLayout.secondaryX(i, secondaryShown, extraWidth),
                    BeaconPanelLayout.MOD_SECONDARY_Y);
        }
        updatePowerButtons();
    }

    private void addPowerButton(ResourceKey<BeaconFunction> key, int x, int y) {
        BeaconFunction power = ModRegistries.FUNCTIONS.getValue(key);
        ItemStack icon = power == null ? ItemStack.EMPTY : power.icon();
        int level = power == null ? 1 : PowerSelectionRule.requiredLevel(power.slot(), power.minPyramidLevel());
        BeaconStyleButton button = BeaconStyleButton.withIcon(
                leftPos + x, topPos + y, BeaconFunction.name(key), icon, () -> choosePower(key));
        button.tooltip(Component.empty()
                .append(BeaconFunction.name(key))
                .append("\n")
                .append(Component.translatable(PREFIX + "power.level", level)));
        powerButtons.add(addRenderableWidget(button));
        buttonPowers.add(key);
    }

    private BeaconScreenAccessor vanilla() {
        // The mixin adds the interface to the vanilla screen at run time.
        return (BeaconScreenAccessor) (Object) this;
    }

    /** Gives the power of a mod of the beacon, from the data of the menu. */
    @Nullable
    private ResourceKey<BeaconFunction> currentPower() {
        int index = functions.functionIndex();
        List<ResourceKey<BeaconFunction>> all = FunctionList.sorted();
        return index >= 0 && index < all.size() ? all.get(index) : null;
    }

    /** Before the first choice of the player, the choice follows the powers of the beacon. */
    private void followTheBeacon() {
        choice.follow(menu.getPrimaryEffect(), menu.getSecondaryEffect(), currentPower());
    }

    /** Gives the choice to the vanilla parts of the screen, so that the vanilla buttons show it. */
    private void writeVanillaChoice() {
        followTheBeacon();
        vanilla().safehaven$setPrimary(choice.primary());
        vanilla().safehaven$setSecondary(choice.secondary());
        choice.markShown();
    }

    /** Reads a click on a vanilla power button. A vanilla power removes the power of a mod of the same slot. */
    private void readVanillaChoice() {
        choice.readVanilla(vanilla().safehaven$getPrimary(), vanilla().safehaven$getSecondary());
        writeVanillaChoice();
        updatePowerButtons();
    }

    @Nullable
    private static PowerSlot powerSlot(@Nullable ResourceKey<BeaconFunction> key) {
        BeaconFunction power = key == null ? null : ModRegistries.FUNCTIONS.getValue(key);
        return power == null ? null : power.slot();
    }

    private void choosePower(ResourceKey<BeaconFunction> key) {
        followTheBeacon();
        choice.choosePower(key);
        writeVanillaChoice();
        updatePowerButtons();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        writeVanillaChoice();
        boolean result = super.mouseClicked(event, doubleClick);
        readVanillaChoice();
        return result;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        writeVanillaChoice();
        boolean result = super.keyPressed(event);
        readVanillaChoice();
        return result;
    }

    @Override
    public void containerTick() {
        writeVanillaChoice();
        super.containerTick();
        updatePowerButtons();
    }

    private void updatePowerButtons() {
        int levels = menu.getLevels();
        for (int i = 0; i < powerButtons.size(); i++) {
            ResourceKey<BeaconFunction> key = buttonPowers.get(i);
            BeaconFunction power = ModRegistries.FUNCTIONS.getValue(key);
            BeaconStyleButton button = powerButtons.get(i);
            button.active = power != null
                    && PowerSelectionRule.isAvailable(power.slot(), power.minPyramidLevel(), levels);
            button.setSelected(key.equals(choice.power()));
        }
        if (confirmButton != null) {
            confirmButton.active = canConfirm(levels);
        }
    }

    /** Applies the rule of {@link PowerChoice#canConfirm} to the choice of the player. */
    private boolean canConfirm(int levels) {
        ResourceKey<BeaconFunction> key = choice.power();
        BeaconFunction power = key == null ? null : ModRegistries.FUNCTIONS.getValue(key);
        return PowerChoice.canConfirm(
                levels,
                VanillaPowers.primaryRow(choice.primary()),
                VanillaPowers.secondaryKind(choice.primary(), choice.secondary()),
                power == null ? null : power.slot(),
                power == null ? 1 : power.minPyramidLevel(),
                choice.removesPowers(menu.getPrimaryEffect(), menu.getSecondaryEffect(), currentPower()));
    }

    /** Sends the choice to the server: first the power of a mod, then the vanilla powers. The server checks the rule. */
    private void confirm() {
        if (minecraft.gameMode == null || minecraft.player == null) {
            return;
        }
        followTheBeacon();
        ResourceKey<BeaconFunction> power = choice.power();
        int button = power == null
                ? FunctionButtons.NONE
                : FunctionButtons.buttonOf(FunctionList.sorted().indexOf(power));
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        Objects.requireNonNull(minecraft.getConnection())
                .send(new ServerboundSetBeaconPacket(
                        Optional.ofNullable(choice.primary()), Optional.ofNullable(choice.secondary())));
        minecraft.player.closeContainer();
    }

    /**
     * Draws the panel of the mod in place of the vanilla panel. The method does not call the vanilla method, because the
     * vanilla method also draws the vanilla panel and the payment items.
     */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractTransparentBackground(graphics);
        minecraft.gui.extractDeferredSubtitles();
        int left = leftPos;
        int top = topPos;
        int upper = BeaconPanelLayout.UPPER_HEIGHT;
        int lower = BeaconPanelLayout.HEIGHT - upper;
        // The upper part: four parts of the texture, and one stretched column between two parts.
        int half = BeaconPanelLayout.SECONDARY_EXTRA / 2;
        int[] splits = {
            BeaconPanelLayout.UPPER_SPLIT, BeaconPanelLayout.SECONDARY_LEFT_SPLIT, BeaconPanelLayout.SECONDARY_RIGHT_SPLIT
        };
        int[] stretches = {extraWidth, half, BeaconPanelLayout.SECONDARY_EXTRA - half};
        int u = 0;
        int x = left;
        for (int i = 0; i < splits.length; i++) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, top, u, 0, splits[i] - u, upper, TEXTURE_SIZE, TEXTURE_SIZE);
            x += splits[i] - u;
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, top, splits[i] - 1, 0, stretches[i], upper, 1, upper,
                    TEXTURE_SIZE, TEXTURE_SIZE);
            x += stretches[i];
            u = splits[i];
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, top, u, 0, BeaconPanelLayout.VANILLA_WIDTH - u, upper, TEXTURE_SIZE, TEXTURE_SIZE);
        int lowerSplit = BeaconPanelLayout.LOWER_SPLIT;
        int lowerStretch = extraWidth + BeaconPanelLayout.SECONDARY_EXTRA;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top + upper, 0, upper, lowerSplit, lower, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + lowerSplit, top + upper, LOWER_FILL_U, upper,
                lowerStretch, lower, 1, lower, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + lowerSplit + lowerStretch, top + upper, lowerSplit, upper,
                BeaconPanelLayout.VANILLA_WIDTH - lowerSplit, lower, TEXTURE_SIZE, TEXTURE_SIZE);
        // The consumable row: a grey area in place of the marks between the vanilla payment items.
        graphics.fill(
                left + BeaconPanelLayout.ROW_LEFT,
                top + BeaconPanelLayout.ROW_TOP,
                left + BeaconPanelLayout.slotX(extraWidth) - 2,
                top + BeaconPanelLayout.ROW_BOTTOM,
                PANEL_GREY);
        List<Item> consumables = consumables();
        for (int i = 0; i < Math.min(BeaconPanelLayout.ROW_ICONS, consumables.size()); i++) {
            graphics.item(
                    new ItemStack(consumables.get(i)),
                    left + BeaconPanelLayout.ROW_ICON_X + i * BeaconPanelLayout.ROW_ICON_STEP,
                    top + BeaconPanelLayout.ROW_ICON_Y);
        }
    }

    private static List<Item> consumables() {
        List<Item> items = new ArrayList<>();
        BuiltInRegistries.ITEM.get(ModTags.CONSUMABLES).ifPresent(tag -> tag.forEach(item -> items.add(item.value())));
        return items;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        drawTitle(graphics, PRIMARY_LABEL, BeaconPanelLayout.primaryLabelX(extraWidth), BeaconPanelLayout.PRIMARY_LEFT,
                BeaconPanelLayout.primaryRight(extraWidth));
        drawTitle(graphics, SECONDARY_LABEL, BeaconPanelLayout.secondaryLabelX(extraWidth),
                BeaconPanelLayout.secondaryLeft(extraWidth), BeaconPanelLayout.secondaryRight(extraWidth));
        long remaining = functions.remainingTicks();
        if (remaining <= 0) {
            drawRowLine(graphics, 0, Component.translatable(PREFIX + "stock.empty"), INACTIVE_COLOR);
        } else if (FuelRules.isLow(remaining)) {
            drawRowLine(graphics, 0, Component.translatable(PREFIX + "stock.low", CostRules.days(remaining, ClientLocale.current())),
                    INACTIVE_COLOR);
        } else {
            drawRowLine(graphics, 0, Component.translatable(PREFIX + "stock", CostRules.days(remaining, ClientLocale.current())), TEXT_COLOR);
        }
        int ticks = functions.ticksPerItem();
        drawRowLine(graphics, 1,
                Component.translatable(PREFIX + "cost.short", CostRules.minutes(ticks), CostRules.seconds(ticks)),
                TEXT_COLOR);
        drawRowLine(graphics, 2, stateText(), stateColor());
    }

    private Component stateText() {
        String key = stateKey();
        if (key.equals("active") && functions.hasLoadedChunks()) {
            return Component.translatable(PREFIX + "state.active.chunks", functions.loadedChunks(),
                    functions.areaChunks());
        }
        return Component.translatable(PREFIX + "state." + key);
    }

    private String stateKey() {
        if (functions.isOff()) {
            return "off";
        } else if (functions.functionIndex() < 0) {
            return "none";
        }
        return functions.isActive() ? "active" : "inactive";
    }

    private int stateColor() {
        return switch (stateKey()) {
            case "off", "inactive" -> INACTIVE_COLOR;
            // Red when a limit gives the beacon fewer chunks than its area.
            case "active" -> functions.hasLoadedChunks() && functions.loadedChunks() < functions.areaChunks()
                    ? INACTIVE_COLOR
                    : ACTIVE_COLOR;
            default -> TEXT_COLOR;
        };
    }

    /**
     * Draws the title of a dark section at its center, with {@link BeaconPanelLayout#TITLE_MARGIN} at each side. The
     * title moves to stay in the section. If the title is too wide, it ends with "...".
     */
    private void drawTitle(GuiGraphicsExtractor graphics, Component title, int center, int left, int right) {
        int room = BeaconPanelLayout.titleRoom(left, right);
        int minX = left + BeaconPanelLayout.TITLE_MARGIN;
        FormattedCharSequence text;
        int width = font.width(title);
        if (width <= room) {
            text = title.getVisualOrderText();
        } else {
            FormattedText cut = font.substrByWidth(title, room - font.width(ELLIPSIS));
            text = Language.getInstance().getVisualOrder(FormattedText.composite(cut, ELLIPSIS));
            width = font.width(text);
        }
        int x = Math.max(minX, Math.min(center - width / 2, minX + room - width));
        graphics.text(font, text, x, BeaconPanelLayout.LABEL_Y, LABEL_COLOR);
    }

    /** Draws a line of the consumable row. If the text is too wide, it ends with "...". */
    private void drawRowLine(GuiGraphicsExtractor graphics, int line, Component text, int color) {
        int x = BeaconPanelLayout.ROW_TEXT_X;
        int y = BeaconPanelLayout.rowTextY(line);
        int space = BeaconPanelLayout.rowTextRight(extraWidth) - x;
        if (font.width(text) <= space) {
            graphics.text(font, text, x, y, color, false);
            return;
        }
        FormattedText cut = font.substrByWidth(text, space - font.width(ELLIPSIS));
        graphics.text(
                font, Language.getInstance().getVisualOrder(FormattedText.composite(cut, ELLIPSIS)), x, y, color, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        writeVanillaChoice();
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        List<Component> tooltip = hoverTooltip(mouseX - leftPos, mouseY - topPos);
        if (tooltip != null) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            tooltip.forEach(line -> lines.addAll(font.split(line, 200)));
            graphics.setTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
    }

    /**
     * Gives the tooltip of the part of the screen under the mouse.
     *
     * @param x the horizontal position of the mouse, from the left of the panel
     * @param y the vertical position of the mouse, from the top of the panel
     * @return the lines of the tooltip, or null when the mouse is not on a part of the consumable row
     */
    @Nullable
    private List<Component> hoverTooltip(int x, int y) {
        if (!menu.getCarried().isEmpty()) {
            return null;
        }
        if (hoveredSlot != null && hoveredSlot.index == BeaconMenuFunctions.STOCK_SLOT) {
            return hoveredSlot.hasItem() ? null : stockTooltip();
        }
        int textLeft = BeaconPanelLayout.ROW_TEXT_X;
        int top = BeaconPanelLayout.rowTextY(0);
        if (y < top || y >= top + BeaconPanelLayout.ROW_LINES * BeaconPanelLayout.ROW_LINE_HEIGHT) {
            return null;
        }
        if (x >= BeaconPanelLayout.ROW_ICON_X && x < textLeft) {
            return stockTooltip();
        }
        if (x < textLeft || x >= BeaconPanelLayout.rowTextRight(extraWidth)) {
            return null;
        }
        int line = (y - top) / BeaconPanelLayout.ROW_LINE_HEIGHT;
        if (line < 2) {
            int ticks = functions.ticksPerItem();
            return List.of(
                    Component.translatable(PREFIX + "stock.tooltip", CostRules.days(functions.remainingTicks(), ClientLocale.current())),
                    Component.translatable(PREFIX + "cost", CostRules.minutes(ticks), CostRules.seconds(ticks)),
                    Component.translatable(PREFIX + "cost.stack", CostRules.STACK_SIZE, CostRules.stackDays(ticks, ClientLocale.current())));
        }
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(PREFIX + "state." + stateKey() + ".tooltip"));
        if (functions.hasLoadedChunks()) {
            lines.add(Component.translatable(
                    PREFIX + "chunks.tooltip",
                    functions.loadedChunks(),
                    functions.areaChunks(),
                    functions.serverChunks(),
                    functions.serverLimit()));
            lines.add(functions.hasOwner()
                    ? Component.translatable(
                            PREFIX + "chunks.owner.tooltip", functions.ownerChunks(), functions.playerLimit())
                    : Component.translatable(PREFIX + "chunks.owner.none.tooltip"));
        }
        return lines;
    }

    private List<Component> stockTooltip() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(PREFIX + "stock.accepts"));
        consumables().forEach(item -> lines.add(Component.literal("- ").append(item.getDefaultInstance().getHoverName())));
        return lines;
    }
}
