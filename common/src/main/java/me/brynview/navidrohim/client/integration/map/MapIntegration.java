package me.brynview.navidrohim.client.integration.map;

import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.integration.map.groups.MapModIntegrationWaypointGroup;
import net.minecraft.client.player.LocalPlayer;

public interface MapIntegration
{
    void init(MapModIntegrationWaypointGroup group);

    default void addWaypoint(AbstractEntry entry) {}

    default void editWaypoint(AbstractEntry entry) {}

    default void removeWaypoint(AbstractEntry entry) {}

    default void tick(LocalPlayer player) {}

    default void onDisconnect() {}

    default void addPinsToMap() {}

    default void addWaypointsToCompass(LocalPlayer localPlayer) {}

    default String getName() { return "No map";}
}
