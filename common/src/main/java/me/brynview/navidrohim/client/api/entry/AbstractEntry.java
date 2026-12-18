package me.brynview.navidrohim.client.api.entry;

import me.brynview.navidrohim.BritishCompass;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.TickableAndExpirable;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.renderers.EntryRenderer;
import me.brynview.navidrohim.client.util.ColorHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractEntry implements TickableAndExpirable, Comparable<AbstractEntry>
{
    public record PinSlots(List<String> slots, int widestSlot, int size)
    {
    }

    protected String marker; // What text will be rendered on the compass.
    protected Vec3 position; // Position of the entry in-game.
    protected final String level; // What dimension the entry was made in.
    protected final String entryId; // Unique entry ID. Not used for anything at the moment.
    protected final Map<String, String> customData;
    protected final Minecraft minecraft = Minecraft.getInstance();

    protected EntryRenderer<?> renderer;
    protected EntrySettings settings;

    public int highlightColor;
    public int highlightBgColour;
    public int defaultColour;
    public int distanceFromPlayer;

    public AbstractEntry(Vec3 position, String level, String marker, int colour, EntrySettings settings, Map<String, String> customData)
    {
        // Make copy of customData, as the customData parsed here can be decoded from pin codec, which, provides Maps in the form of `SingletonImmutableBiMap`
        // Which, as it states, are Immutable.
        this.customData = new HashMap<>(customData);
        this.settings = settings;
        this.level = level;
        this.position = position;

        if (this.isSingleton())
        {
            // Non-singleton ID is made up of the entries class, then xyz position, then dimension.
            this.entryId = "%s.".formatted(getType());
        } else
        {
            this.entryId = "%s.%s.%s.%s.%s".formatted(getType(), (int) this.getPosition().x, (int) this.getPosition().y, (int) this.getPosition().z, level);
            // If singleton, it is just the class name so it can be overridden.
        }

        this.setHighlightColor(colour);
        this.setMarker(marker);
    }

    public AbstractEntry(Vec3 position, String level, String marker, int colour, EntrySettings settings)
    {
        this(position, level, marker, colour, settings, new HashMap<>());
    }

    public Vec3 getPosition()
    {
        return position;
    }

    public Vec3 getPosition(float partialTicks)
    {
        return position;
    }

    public String getReadablePosition()
    {
        return "X: %s Y: %s Z: %s".formatted((int) position.x, (int) position.y, (int) position.z);
    }

    public String getCustomData(String key)
    {
        return customData.get(key);
    }

    public void setCustomData(String key, String value)
    {
        try
        {
            customData.put(key, value);
        } catch (Throwable e)
        {
            Constants.LOG.warn("Failed to set custom data for key: {} error: {}", key, e.getMessage());
        }
    }

    public final Map<String, String> getCustomData()
    {
        return customData;
    }


    public String getLevel()
    {

        return level;
    }

    public String getMarker()
    {
        return marker;
    }

    public void setMarker(String marker)
    {
        this.marker = marker;
    }

    public boolean shouldRender()
    {
        return true;
    }

    public EntryRenderer<?> getRenderer()
    {
        return renderer;
    }

    public int getHighlightColor()
    {
        return highlightColor;
    }

    public void setHighlightColor(int highlightColor)
    {
        this.highlightColor = highlightColor;
        this.highlightBgColour = ColorHelper.getBackgroundColour(highlightColor);
        this.defaultColour = ColorHelper.shiftColourToOpacity(highlightColor, 170);
    }

    @Override
    public void removed()
    {
        BritishCompass.getJMIntegration().removeWaypoint(this);
    }

    protected List<String> getInfoSlots()
    {
        List<String> slots = new ArrayList<>();

        if (!canBeEdited())
        {
            slots.add("This pin cannot be edited.");
        }
        slots.add(getReadablePosition());
        slots.add("Distance: %s blocks away".formatted(distanceFromPlayer));

        return slots;
    }

    public final PinSlots getPinSlots()
    {
        List<String> slots = getInfoSlots();
        int widestSlot = 0;

        for (String slot : slots)
        {
            int slotWidth = minecraft.font.width(slot);
            if (slotWidth > widestSlot)
            {
                widestSlot = slotWidth;
            }
        }

        return new PinSlots(slots, widestSlot, slots.size());
    }

    public boolean isSingleton()
    {
        return false;
    }

    public boolean absoluteSingleton()
    {
        return false;
    }

    public final String getId()
    {
        return this.entryId;
    }

    public EntrySettings getSettings()
    {
        return settings;
    }

    @Override
    public String toString()
    {
        return getId();
    }

    public String getExtraInformation(boolean withSeparator)
    {
        return "";
    }

    public String debugString()
    {
        return "DEBUG: isTracked=%s, id=%s, isSingleton=%s, isPersistent=%s".formatted(isTracked(), getId(), isSingleton(), getSettings().isPersistent());
    }

    public boolean canBeEdited()
    {
        return true;
    }

    public boolean isTracked()
    {
        return false;
    }

    public void track(Vec3 position)
    {
        throw new NotImplementedException();
    }

    public void untrack()
    {
        throw new NotImplementedException();
    }

    @Override
    public int compareTo(@NonNull AbstractEntry o)
    {
        return Double.compare(distanceFromPlayer, o.distanceFromPlayer);
    }

    @Override
    public void tick(@NotNull LocalPlayer player)
    {
        distanceFromPlayer = (int) position.distanceTo(player.position()); // TODO: This does NOT need to recalculate every render frame. Fix tomorrow by calculating on every tick or so.
    }
}
