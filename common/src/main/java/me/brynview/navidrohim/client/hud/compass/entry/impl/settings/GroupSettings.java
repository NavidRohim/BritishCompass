package me.brynview.navidrohim.client.hud.compass.entry.impl.settings;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.brynview.navidrohim.client.hud.compass.EntryManager;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntryGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupSettings
{
    public record GroupSetting<T>(String valueName, T defaultValue) {}

    public static final boolean ENABLED = true;

    public final OptionWrapper<Boolean> enabled = OptionWrapper.groupOptionWrapper(ENABLED, "enabled");
    private HashMap<String, Boolean> settingsMap = new HashMap<>();

    public static final Codec<GroupSettings> CODEC = RecordCodecBuilder.create(entrySettingsInstance ->
            entrySettingsInstance.group(
                    Codec.BOOL.fieldOf("enabled").forGetter(GroupSettings::getEnabled),
                    Codec.unboundedMap(Codec.STRING, Codec.BOOL).fieldOf("settings").forGetter(GroupSettings::getSettings)
            ).apply(entrySettingsInstance, GroupSettings::new)
    );

    public GroupSettings(boolean enabled, Map<String, Boolean> settings)
    {
        this.enabled.setValue(enabled);
        this.settingsMap = new HashMap<>(settings);
    }

    public GroupSettings()
    {
    }

    public boolean getEnabled()
    {
        return enabled.getValue();
    }

    private HashMap<String, Boolean> getSettings()
    {
        return settingsMap;
    }

    public boolean getSetting(GroupSetting<Boolean> setting)
    {
        return settingsMap.computeIfAbsent(setting.valueName, _ -> setting.defaultValue);
    }

    public GroupSettings addSetting(GroupSetting<Boolean> setting)
    {
        settingsMap.put(setting.valueName, setting.defaultValue);
        return this;
    }

    public List<OptionWrapper<Boolean>> getOptions()
    {
        List<OptionWrapper<Boolean>> result = new ArrayList<>();
        result.add(this.enabled);
        settingsMap.forEach((k, v) -> result.add(OptionWrapper.groupOptionWrapper(v, k, settingsMap)));

        return result;
    }

    public static JsonObject encodeForGroupSettings()
    {
        JsonObject json = new JsonObject();
        for (AbstractEntryGroup<? extends AbstractEntry> allGroup : EntryManager.getAllGroups().values())
        {
            json.add(allGroup.getType(), allGroup.encodeSettings());
        }

        return json;
    }
}
