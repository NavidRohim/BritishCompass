package me.brynview.navidrohim.client.hud.compass.entry.impl.renderers;

import me.brynview.navidrohim.BritishCompass;
import me.brynview.navidrohim.client.api.entry.compass.CompassContext;
import me.brynview.navidrohim.client.api.entry.renderer.EntryRenderer;
import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.util.GeneralUtils;
import me.brynview.navidrohim.client.util.MathHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

public class CharEntryRenderer extends EntryRenderer<AbstractEntry>
{
    private final FormattedCharSequence charSeq;
    private final int charWidth;

    public CharEntryRenderer(AbstractEntry owner)
    {
        super(owner);

        char charToRender = owner.getMarker().charAt(0);
        this.charSeq = GeneralUtils.getFormattedChar(charToRender);
        this.charWidth = mc.font.width(charSeq);
    }

    @Override
    public void drawMarker(GuiGraphicsExtractor guiGraphicsExtractor, CompassContext context, int x, float yRow)
    {

        int renderX = MathHelper.centerWidthAroundX(charWidth, x) + 1;
        int renderY = context.getYRowOnCompass(yRow) - 1;

        if (shouldTakePriority() && BritishCompass.getConfig().shouldShowPinBackground())
        {
            guiGraphicsExtractor.fill(renderX - 2, renderY - 2, renderX + charWidth + 2, renderY + mc.font.lineHeight, backgroundColour);
            guiGraphicsExtractor.outline(renderX - 3, renderY - 3, charWidth + 5, mc.font.lineHeight + 4, renderColour);
        }

        guiGraphicsExtractor.text(mc.font, charSeq, renderX, renderY, renderColour, owner.getSettings().shouldShowShadow());
    }
}
