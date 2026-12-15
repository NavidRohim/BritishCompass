package me.brynview.navidrohim.common;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.GroupSettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;

import java.util.HashMap;

/*
Default config that will be used if YACL is not installed.
Values in this config cannot be changed as there is no interface to do so.
 */
public class DefaultConfig implements ConfigGetter
{

    public DefaultConfig()
    {
        Constants.LOG.warn("Using default config as YACL is not installed.");
    }

    @Override
    public boolean debug()
    {
        return Constants.DefaultConfigValues.debug;
    }

    @Override
    public boolean shouldRenderCompass()
    {
        return Constants.DefaultConfigValues.shouldRenderCompass;
    }

    @Override
    public boolean shouldRenderHeading()
    {
        return Constants.DefaultConfigValues.shouldRenderHeading;
    }

    @Override
    public boolean shouldShowEntitiesOnCompass()
    {
        return Constants.DefaultConfigValues.shouldShowEntitiesOnCompass;
    }

    @Override
    public boolean shouldShowBuiltinObjectives() {return Constants.DefaultConfigValues.shouldShowBuiltinObjectives;}

    @Override
    public boolean shouldShowPinBackground()
    {
        return Constants.DefaultConfigValues.shouldShowPinBackground;
    }

    @Override
    public boolean shouldShowKeyHelper()
    {
        return Constants.DefaultConfigValues.shouldShowKeyHelper;
    }

    @Override
    public int entityDetectionDistance()
    {
        return Constants.DefaultConfigValues.entityDetectionDistance;
    }

    @Override
    public int getCompassSize()
    {
        return Constants.DefaultConfigValues.compassSize;
    }

    @Override
    public int getCompassY()
    {
        return Constants.DefaultConfigValues.compassY;
    }

    @Override
    public EntrySettings getDefaultPinSettings()
    {
        return EntrySettings.ABSOLUTE_DEFAULTS;
    }

    @Override
    public HashMap<String, GroupSettings> getAllGroupSettings()
    {
        return new HashMap<>();
    }

    @Override
    public PinSearchScreen.SortingMethods getDefaultSortingMethod()
    {
        return PinSearchScreen.SortingMethods.ALPHABETIC;
    }
}
