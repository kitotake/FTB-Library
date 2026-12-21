package dev.ftb.mods.ftblibrary.client.gui.input;

import org.lwjgl.sdl.SDLScancode;
import dev.ftb.mods.ftblibrary.platform.client.PlatformClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

public record Key(KeyEvent event) {
    public boolean is(int k) {
        return event.key() == k;
    }

    public InputConstants.Key getInputMapping() {
        return InputConstants.getKey(event);
    }

    public boolean esc() {
        return event.isEscape();
    }

    public boolean escOrInventory() {
        // arch expect
        //noinspection ConstantValue
        return esc() || matches(Minecraft.getInstance().options.keyInventory);
    }

    public boolean enter() {
        return is(SDLScancode.SDL_SCANCODE_KP_ENTER);
    }

    public boolean backspace() {
        return is(SDLScancode.SDL_SCANCODE_BACKSPACE);
    }

    public boolean cut() {
        return event.isCut();
    }

    public boolean paste() {
        return event.isPaste();
    }

    public boolean copy() {
        return event.isCopy();
    }

    public boolean selectAll() {
        return event.isSelectAll();
    }

    public boolean deselectAll() {
        return is(SDLScancode.SDL_SCANCODE_D) && event.hasControlDown() && !event.hasShiftDown() && !event.hasAltDown();
    }

    public KeyModifiers modifiers() {
        return new KeyModifiers(event.modifiers());
    }

    public boolean matches(KeyMapping keyMapping) {
        return PlatformClient.get().input().matches(keyMapping, event);
    }
}
