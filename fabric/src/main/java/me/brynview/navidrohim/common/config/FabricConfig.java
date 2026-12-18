package me.brynview.navidrohim.common.config;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.EntrySettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;
import me.brynview.navidrohim.client.config.ConfigGetter;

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
    public JsonObject getAllGroupSettings()
    {
        JsonObject savedSettings = FabricConfigSerializer.groupSettings;
        return savedSettings != null ? savedSettings : new JsonObject();
    }

    @Override
    public PinSearchScreen.SortingMethods getDefaultSortingMethod()
    {
        return FabricConfigSerializer.defaultSortingMethod;
    }
}
