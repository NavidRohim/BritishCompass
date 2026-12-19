package me.brynview.navidrohim.client.hud.compass.entry.impl.pins;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.brynview.navidrohim.client.api.entry.compass.CompassContext;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.api.entry.settings.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.TrackedJourney;
import me.brynview.navidrohim.client.api.entry.renderer.EntryRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public class PinEntry extends AbstractEntry
{
    public static final String PIN_ID = "pin";
    public static final Codec<PinEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("marker").forGetter(PinEntry::getMarker),
                    Codec.STRING.fieldOf("level").forGetter(PinEntry::getLevel),
                    Vec3.CODEC.fieldOf("position").forGetter(PinEntry::getPosition),
                    Codec.INT.fieldOf("colour").forGetter(PinEntry::getHighlightColor),
                    EntrySettings.CODEC.fieldOf("settings").forGetter(PinEntry::getSettings),
                    TrackedJourney.CODEC.optionalFieldOf("tracked", TrackedJourney.none()).forGetter(PinEntry::getJourney),
                    Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("customData", new HashMap<>()).forGetter(PinEntry::getCustomData)

            ).apply(instance, PinEntry::new)
    );

    public TrackedJourney trackedJourney;

    public PinEntry(String marker, String level, Vec3 position, Integer colour, EntrySettings settings, TrackedJourney tracked, Map<String, String> customData)
    {
        super(position, level, marker, colour, settings, customData);
        if (tracked.end == null)
        {
            tracked = TrackedJourney.empty();
        }

        this.trackedJourney = tracked;
        this.renderer = new EntryRenderer<>(this);
    }

    public PinEntry(String marker, String level, Vec3 position, Integer colour, EntrySettings settings, TrackedJourney tracked)
    {
        this(marker, level, position, colour, settings, tracked, new HashMap<>());
    }

    @Override
    public String getType()
    {
        return PIN_ID;
    }

    public Tag encode()
    {
        return CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow();
    }

    @Override
    public boolean isTracked()
    {
        return this.trackedJourney.tracked;
    }

    @Override
    public void track(Vec3 position)
    {
        this.trackedJourney.tracked = true;
        this.trackedJourney.setStartPosition(position);
        this.trackedJourney.setEndPosition(this.getPosition());
    }

    @Override
    public void untrack()
    {
        this.trackedJourney.reset();
        this.renderer.onUnfocus();
    }

    public void drawJourneyInfo(GuiGraphicsExtractor guiGraphicsExtractor, CompassContext context, boolean viewingCompass)
    {
        getRenderer().calculateState(context);
        int progressPercentage = (int) getJourney().getJourneyProgress(context.playerPosition);
        guiGraphicsExtractor.text(context.font, getMarker(), context.rightContentX, context.getYRowOnCompass(-1), getRenderer().renderColour);
        getRenderer().drawProgressAndInfo(guiGraphicsExtractor, context, context.rightContentX, 1, progressPercentage);

        if (viewingCompass)
        {
            guiGraphicsExtractor.text(context.font, Compass.ENTITY, getRenderer().getX(), context.y, getRenderer().renderColour);
        }
    }

    public TrackedJourney getJourney()
    {
        return trackedJourney;
    }
}
