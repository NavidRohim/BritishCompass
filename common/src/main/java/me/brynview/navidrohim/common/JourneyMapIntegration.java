package me.brynview.navidrohim.common;

import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.impl.entrygroup.JMWaypointGroup;
import net.minecraft.client.player.LocalPlayer;

public interface JourneyMapIntegration
{
    default void addWaypoint(AbstractEntry entry) {}

    default void editWaypoint(AbstractEntry entry) {}

    default void removeWaypoint(AbstractEntry entry) {}

    default void refresh() {}

    default void addWaypointsToCompass(JMWaypointGroup group, LocalPlayer localPlayer) {}
}
