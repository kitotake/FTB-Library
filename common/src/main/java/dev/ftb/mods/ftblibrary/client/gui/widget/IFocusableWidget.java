package dev.ftb.mods.ftblibrary.client.gui.widget;

public interface IFocusableWidget extends net.minecraft.client.gui.components.events.GuiEventListener {
    boolean isFocused();

    void setFocused(boolean v);
}
