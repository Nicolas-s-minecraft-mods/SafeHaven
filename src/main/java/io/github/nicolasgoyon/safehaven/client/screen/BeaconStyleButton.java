package io.github.nicolasgoyon.safehaven.client.screen;

import io.github.nicolasgoyon.safehaven.menu.BeaconPanelLayout;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * A button with the look of the vanilla beacon power buttons: the same size and the same sprites. The button shows an
 * item icon or a short text.
 */
public final class BeaconStyleButton extends AbstractButton {
    private static final Identifier BUTTON = Identifier.withDefaultNamespace("container/beacon/button");
    private static final Identifier SELECTED =
            Identifier.withDefaultNamespace("container/beacon/button_selected");
    private static final Identifier HIGHLIGHTED =
            Identifier.withDefaultNamespace("container/beacon/button_highlighted");
    private static final Identifier DISABLED =
            Identifier.withDefaultNamespace("container/beacon/button_disabled");

    /** The color of a text on the button. It is the color of the labels of the vanilla beacon screen. */
    private static final int TEXT_COLOR = 0xFFE0E0E0;

    private final ItemStack icon;
    @Nullable
    private final Identifier sprite;
    private final Component text;
    private final Runnable action;
    private boolean selected;

    private BeaconStyleButton(
            int x,
            int y,
            Component message,
            ItemStack icon,
            @Nullable Identifier sprite,
            Component text,
            Runnable action) {
        super(x, y, BeaconPanelLayout.BUTTON_SIZE, BeaconPanelLayout.BUTTON_SIZE, message);
        this.icon = icon;
        this.sprite = sprite;
        this.text = text;
        this.action = action;
        setTooltip(Tooltip.create(message));
    }

    /**
     * Makes a button with an item icon.
     *
     * @param x the horizontal position on the screen
     * @param y the vertical position on the screen
     * @param message the name of the button: the tooltip and the narration
     * @param icon the item icon
     * @param action the action of a click
     * @return the button
     */
    public static BeaconStyleButton withIcon(int x, int y, Component message, ItemStack icon, Runnable action) {
        return new BeaconStyleButton(x, y, message, icon, null, Component.empty(), action);
    }

    /**
     * Makes a button with a short text.
     *
     * @param x the horizontal position on the screen
     * @param y the vertical position on the screen
     * @param message the name of the button: the tooltip and the narration
     * @param text the text on the button, one or two characters
     * @param action the action of a click
     * @return the button
     */
    public static BeaconStyleButton withText(int x, int y, Component message, Component text, Runnable action) {
        return new BeaconStyleButton(x, y, message, ItemStack.EMPTY, null, text, action);
    }

    /**
     * Makes a button with a sprite of 18 x 18 pixels, for example the vanilla sprite of the button "Done".
     *
     * @param x the horizontal position on the screen
     * @param y the vertical position on the screen
     * @param message the name of the button: the tooltip and the narration
     * @param sprite the sprite
     * @param action the action of a click
     * @return the button
     */
    public static BeaconStyleButton withSprite(
            int x, int y, Component message, Identifier sprite, Runnable action) {
        return new BeaconStyleButton(x, y, message, ItemStack.EMPTY, sprite, Component.empty(), action);
    }

    /**
     * Sets the tooltip of the button.
     *
     * @param tooltip the lines of the tooltip
     * @return this button
     */
    public BeaconStyleButton tooltip(Component tooltip) {
        setTooltip(Tooltip.create(tooltip));
        return this;
    }

    /**
     * Marks the button as selected. A selected button uses the sprite of a selected power.
     *
     * @param selected true for a selected button
     */
    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    /**
     * Tells if the button is selected.
     *
     * @return true for a selected button
     */
    public boolean isSelected() {
        return selected;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        if (!selected) {
            action.run();
        }
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Identifier background;
        if (!active) {
            background = DISABLED;
        } else if (selected) {
            background = SELECTED;
        } else if (isHoveredOrFocused()) {
            background = HIGHLIGHTED;
        } else {
            background = BUTTON;
        }
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, background, getX(), getY(), width, height);
        if (sprite != null) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, getX() + 2, getY() + 2, 18, 18);
        } else if (!icon.isEmpty()) {
            graphics.item(icon, getX() + 3, getY() + 3);
        } else {
            var font = Minecraft.getInstance().font;
            graphics.centeredText(font, text, getX() + width / 2, getY() + (height - 8) / 2, TEXT_COLOR);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
