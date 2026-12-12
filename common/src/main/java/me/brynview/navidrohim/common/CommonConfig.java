package me.brynview.navidrohim.common;

import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;

/*
Any new mod loaders should implement this
 */
public interface CommonConfig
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

    PinSearchScreen.SortingMethods getDefaultSortingMethod();
}
