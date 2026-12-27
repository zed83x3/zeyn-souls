package dev.zeyn.souls.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Isolates the render-method signature that changed in 26.4. */
public abstract class CompatScreen extends Screen {
    protected CompatScreen(Component title) {
        super(title);
    }

    protected abstract void drawContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        drawContents(graphics, (int) graphics.mouseX(), (int) graphics.mouseY());
        super.extractRenderState(graphics);
    }
}
