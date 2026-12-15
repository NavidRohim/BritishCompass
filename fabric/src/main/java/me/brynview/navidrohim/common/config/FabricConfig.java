package me.brynview.navidrohim.common.config;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.EntryManager;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.GroupSettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;
import me.brynview.navidrohim.common.ConfigGetter;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;

public class FabricConfig implements ConfigGetter
{
    @Override
    public boolean debug()
    {
        return FabricConfigSerializer.debug;
    }

    @Override
    public boolean shouldRenderCompass()
    {
        return FabricConfigSerializer.shouldRenderCompass;
    }

    @Override
    public boolean shouldRenderHeading()
    {
        return FabricConfigSerializer.shouldRenderHeading;
    }

    @Override
    public boolean shouldShowEntitiesOnCompass()
    {
        return FabricConfigSerializer.shouldShowEntitiesOnCompass;
    }

    @Override
    public boolean shouldShowBuiltinObjectives()
    {
        return FabricConfigSerializer.shouldShowBuiltinObjectives;
    }

    @Override
    public boolean shouldShowPinBackground()
    {
        return FabricConfigSerializer.shouldShowPinBackground;
    }

    @Override
    public boolean shouldShowKeyHelper()
    {
        return FabricConfigSerializer.shouldShowKeyHelper;
    }

    @Override
    public int entityDetectionDistance()
    {
        return FabricConfigSerializer.entityDetectionDistance;
    }

    @Override
    public int getCompassSize()
    {
        return FabricConfigSerializer.compassSize;
    }

    @Override
    public int getCompassY()
    {
        return FabricConfigSerializer.compassY;
    }

    @Override
    public EntrySettings getDefaultPinSettings()
    {
        JsonObject savedSettings = FabricConfigSerializer.defaultPinSettings;
        if (savedSettings == null || savedSettings.isEmpty())
        {
            return EntrySettings.ABSOLUTE_DEFAULTS;
        }

        return EntrySettings.CODEC.parse(JsonOps.INSTANCE, savedSettings)
                .resultOrPartial(error -> Constants.LOG.warn("Invalid default pin settings: {}", error))
                .orElseGet(EntrySettings::defaults);
    }

    @Override
    public HashMap<String, GroupSettings> getAllGroupSettings()
    {
        JsonObject savedGroupSettings = FabricConfigSerializer.groupSettings;
        HashMap<String, GroupSettings> groupSettings = new HashMap<>();

        if (savedGroupSettings == null || savedGroupSettings.isEmpty())
        {
            return groupSettings;
        }

        savedGroupSettings.entrySet().forEach(entry ->
        {
            @Nullable AbstractEntryGroup<?> entryGroup = EntryManager.getAllGroups().getOrDefault(entry.getKey(), null);
            if (entryGroup != null && entryGroup.configurableInConfig())
            {
                Codec<GroupSettings> settingsCodec = entryGroup.getSettingsCodec();
                GroupSettings instanceFromConfig = settingsCodec.parse(JsonOps.INSTANCE, entry.getValue()).getOrThrow();
                groupSettings.put(entry.getKey(), instanceFromConfig);
            } else if (entryGroup == null) {
                Constants.LOG.info("Smart group \"{}\" is within config, but no equivalent class is found! Maybe an outdated version.", entry.getKey());
            }
        });

        return groupSettings;
    }

    @Override
    public PinSearchScreen.SortingMethods getDefaultSortingMethod()
    {
        return FabricConfigSerializer.defaultSortingMethod;
    }
}
