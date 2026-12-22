package dev.ftb.mods.ftblibrary.client.gui;

import dev.ftb.mods.ftblibrary.client.gui.input.Key;
import dev.ftb.mods.ftblibrary.client.gui.input.MouseButton;
import dev.ftb.mods.ftblibrary.client.gui.widget.BaseScreen;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class MenuScreenWrapper<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> implements IScreenWrapper {
    private final BaseScreen wrappedGui;
    private final TooltipList tooltipList;
    private boolean drawSlots = true;

    public MenuScreenWrapper(BaseScreen wrappedGui, T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        this.wrappedGui = wrappedGui;
        tooltipList = new TooltipList();
    }

    public MenuScreenWrapper<T> disableSlotDrawing() {
        drawSlots = false;
        return this;
    }

    @Override
    public void init() {
        // 26.4 : super.init() cree les widgets de slots, la taille doit etre connue avant
        wrappedGui.initGui();
        imageWidth = wrappedGui.width;
        imageHeight = wrappedGui.height;
        super.init();
        leftPos = wrappedGui.getX();
        topPos = wrappedGui.getY();
    }

    @Override
    public boolean isPauseScreen() {
        return wrappedGui.doesGuiPauseGame();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean flag) {
        wrappedGui.updateMouseOver((int) event.x(), (int) event.y());

        if (event.button() == MouseButton.BACK.id) {
            wrappedGui.onBack();
            return true;
        } else {
            return wrappedGui.mousePressed(MouseButton.get(event.button())) || super.mouseClicked(event, flag);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        wrappedGui.updateMouseOver((int) event.x(), (int) event.y());
        wrappedGui.mouseReleased(MouseButton.get(event.button()));
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dirX, double dirY) {
        return wrappedGui.mouseScrolled(x, y, dirX, dirY) || super.mouseScrolled(x, y, dirX, dirY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        var key = new Key(event);
        if (wrappedGui.keyPressed(key)) {
            return true;
        } else {
            if (key.backspace()) {
                wrappedGui.onBack();
                return true;
            } else if (wrappedGui.onClosedByKey(key)) {
                if (shouldCloseOnEsc()) {
                    // false is important here; menu-based screens are driven by messages from the server,
                    //   so we can't just switch between screens
                    wrappedGui.closeGui(false);
                }
                return true;
            }

            return super.keyPressed(event);
        }
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
//        var key = new Key(event.key(), event.scancode(), event.modifiers(), event);
        return wrappedGui.keyReleased(new Key(event)) || super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return wrappedGui.charTyped(event) || super.charTyped(event);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        var theme = wrappedGui.getTheme();
        if (wrappedGui.drawDefaultBackground(graphics)) {
            super.extractBackground(graphics);
        }
        wrappedGui.draw(graphics, theme, leftPos, topPos, imageWidth, imageHeight);

        if (drawSlots) {
            for (var slot : menu.slots) {
                theme.drawContainerSlot(graphics, leftPos + slot.x, topPos + slot.y, 16, 16);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        int mouseX = (int) graphics.mouseX();
        int mouseY = (int) graphics.mouseY();
        graphics.pose().pushMatrix();
        graphics.pose().translate(-leftPos, -topPos);

        var theme = wrappedGui.getTheme();
        wrappedGui.drawForeground(graphics, theme, leftPos, topPos, imageWidth, imageHeight);
        wrappedGui.drawModalPanels(graphics, theme);

        wrappedGui.addMouseOverText(tooltipList);

        graphics.pose().pushMatrix();
        if (!tooltipList.shouldRender()) {
            wrappedGui.getIngredientUnderMouse().ifPresent(underMouse -> {
                if (underMouse.tooltip()) {
                    var ingredient = underMouse.ingredient();
                    if (ingredient instanceof ItemStack stack && !stack.isEmpty()) {
                        graphics.setTooltipForNextFrame(theme.getFont(), stack, mouseX, mouseY);
                    }
                }
            });
        } else {
            graphics.setTooltipForNextFrame(theme.getFont(), tooltipList.getLines(), Optional.empty(), mouseX, Math.max(mouseY, 18));
        }
        graphics.pose().popMatrix();

        tooltipList.reset();

        graphics.pose().popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        extractBackground(graphics);
        wrappedGui.updateGui((int) graphics.mouseX(), (int) graphics.mouseY(), (float) graphics.partialTicks());
        super.extractRenderState(graphics);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        wrappedGui.tick();
    }

    @Override
    public BaseScreen getGui() {
        return wrappedGui;
    }

    @Override
    public void removed() {
        wrappedGui.onClosed();
        super.removed();
    }
}
