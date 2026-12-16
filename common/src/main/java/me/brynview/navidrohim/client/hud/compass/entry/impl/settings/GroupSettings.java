package me.brynview.navidrohim.client.hud.compass.entry.impl.settings;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.brynview.navidrohim.client.hud.compass.EntryManager;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntryGroup;

import java.util.List;

public class GroupSettings
{
    public static final boolean ENABLED = true;

    public final OptionWrapper<Boolean> enabled = OptionWrapper.groupOptionWrapper(ENABLED, "enabled");

    public static final Codec<GroupSettings> CODEC = RecordCodecBuilder.create(entrySettingsInstance ->
            entrySettingsInstance.group(
                    Codec.BOOL.fieldOf("enabled").forGetter(GroupSettings::getEnabled)
            ).apply(entrySettingsInstance, GroupSettings::new)
    );

    private final List<OptionWrapper<Boolean>> OPTIONS = List.of(enabled);

    public GroupSettings(boolean enabled)
    {
        this.enabled.setValue(enabled);
    }

    public GroupSettings()
    {
    }

    public boolean getEnabled()
    {
        return enabled.getValue();
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled.setValue(enabled);
    }

    public List<OptionWrapper<Boolean>> getOptions()
    {
        return OPTIONS;
    }

    public static JsonObject encodeForGroupSettings()
    {
        JsonObject json = new JsonObject();
        for (AbstractEntryGroup<? extends AbstractEntry, ? extends GroupSettings> allGroup : EntryManager.getAllGroups().values())
        {
            json.add(allGroup.getType(), allGroup.encodeSettings());
        }

        return json;
    }
}
