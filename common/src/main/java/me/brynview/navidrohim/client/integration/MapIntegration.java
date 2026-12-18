package me.brynview.navidrohim.client.integration;

import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.impl.entrygroup.MapModIntegrationWaypointGroup;
import net.minecraft.client.player.LocalPlayer;

public interface MapIntegration
{
    default void addWaypoint(AbstractEntry entry) {}

    default void editWaypoint(AbstractEntry entry) {}

    default void removeWaypoint(AbstractEntry entry) {}

    default void tick(LocalPlayer player) {}

    default void onDisconnect() {}

    default void addPinsToMap() {}

    default void addWaypointsToCompass(MapModIntegrationWaypointGroup group, LocalPlayer localPlayer) {}
}
