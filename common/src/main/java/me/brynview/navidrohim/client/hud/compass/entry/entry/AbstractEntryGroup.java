package me.brynview.navidrohim.client.hud.compass.entry.entry;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.TickableAndExpirable;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.GroupSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/*
An entry group is just a list of entries. Each entry is normal and can be a subclass of DefaultEntry.
But, the entries will only have the end tick and not any other tick in the TickableAndExpirable interface.
Instead, the EntryGroup will tick which can dictate behaviour for the child entries.
 */
public abstract class AbstractEntryGroup<T extends AbstractEntry, S extends GroupSettings> implements TickableAndExpirable
{
    private final String level;
    private final List<T> entries = new ArrayList<>();
    private final List<T> pendingRemoved = new ArrayList<>();
    private final Codec<S> settingsCodec;
    protected S settings;

    protected AbstractEntryGroup(@Nullable ResourceKey<Level> level, Codec<S> settingsCodec, S defaults)
    {
        this.settingsCodec = settingsCodec;
        this.settings = defaults;
        this.level = level != null ? level.identifier().toString() : "all";
    }

    public void setSettings(S settings)
    {
        this.settings = settings;
    }

    public S getSettings()
    {
        return settings;
    }

    public void loadSettings(JsonElement savedSettings)
    {
        settingsCodec.parse(JsonOps.INSTANCE, savedSettings)
                .resultOrPartial(error -> Constants.LOG.warn("Invalid settings for {}: {}", getType(), error))
                .ifPresent(this::setSettings);
    }

    public JsonElement encodeSettings()
    {
        return settingsCodec.encodeStart(JsonOps.INSTANCE, settings).getOrThrow();
    }

    public List<T> getEntries()
    {
        return entries;
    }

    public void addEntry(T entry)
    {
        entries.add(entry);
    }

    public void removeEntry(T entry)
    {
        pendingRemoved.add(entry);
    }

    public void clearEntries()
    {
        entries.clear();
    }

    public void renderExtra(GuiGraphicsExtractor guiGraphicsExtractor, Compass.CompassRenderContext context) {}

    @Override
    public void endTick(@NotNull LocalPlayer player)
    {
        getEntries().forEach(entry -> entry.endTick(player));
    }

    @Override
    public void tick(@NotNull LocalPlayer player)
    {
        pendingRemoved.clear();
        getEntries().forEach(entry -> entry.tick(player));
        pendingRemoved.forEach(entries::remove);
    }

    @Override
    public String getLevel()
    {
        return level;
    }

    public Component groupName()
    {
        return Component.translatable("br.smart_groups." + getType() + ".name");
    }

    public Component groupDescription()
    {
        return Component.translatable("br.smart_groups." + getType() + ".description");
    }

    public boolean configurableInConfig()
    {
        return false;
    }
}
