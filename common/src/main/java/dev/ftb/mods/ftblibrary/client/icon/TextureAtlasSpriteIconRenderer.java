package dev.ftb.mods.ftblibrary.client.icon;

import dev.ftb.mods.ftblibrary.icon.TextureAtlasSpriteIcon;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;

public enum TextureAtlasSpriteIconRenderer implements IconRenderer<TextureAtlasSpriteIcon> {
    INSTANCE;

    @Override
    public void render(TextureAtlasSpriteIcon icon, GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        graphics.blitSprite(GuiPipeline.TEXTURED, icon.getSpriteRef().sprite(), x, y, w, h, icon.getColor().rgba());
    }
}
