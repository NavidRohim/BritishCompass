package me.brynview.navidrohim.client.config;

import com.google.gson.JsonObject;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.EntrySettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;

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

    JsonObject getAllGroupSettings();

    PinSearchScreen.SortingMethods getDefaultSortingMethod();

}
