package me.brynview.navidrohim.common;

import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.GroupSettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;

import java.util.HashMap;

/*
Any new mod loaders should implement this
 */
public interface ConfigGetter
{
    boolean debug();

    boolean shouldRenderCompass();

    boolean shouldRenderHeading();

    boolean shouldShowEntitiesOnCompass();

    boolean shouldShowBuiltinObjectives();

    boolean shouldShowPinBackground();

    boolean shouldShowKeyHelper();

    int entityDetectionDistance();

    int getCompassSize();

    int getCompassY();

    EntrySettings getDefaultPinSettings();

    HashMap<String, GroupSettings> getAllGroupSettings();

    PinSearchScreen.SortingMethods getDefaultSortingMethod();

}
