package net.drakma.techlights.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class GuideBookScreen extends AbstractV26GuideBookScreen {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        renderGuide(graphics);
    }
}
