package me.brynview.navidrohim.client.integration;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.api.events.CompassEvents;
import me.brynview.navidrohim.client.integration.map.MapIntegration;
import me.brynview.navidrohim.client.integration.map.XaerosIntegration;
import me.brynview.navidrohim.client.integration.map.groups.MapModIntegrationWaypointGroup;
import me.brynview.navidrohim.platform.Services;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.NotNull;

public final class IntegrationHandler
{
    private static final String XAEROS_MOD_ID = "xaerominimap";
    private static final String JM_MOD_ID = "journeymap";
    public static final String JM_PIN_GROUP_NAME = "Pins";

    private static MapIntegration mapMod = _ -> {};
    public static MapModIntegrationWaypointGroup mapModIntegrationWaypointGroup;

    private static void initEvents()
    {
        if (mapModIntegrationWaypointGroup != null)
        {
            Constants.LOG.error("Two map mods are installed at the same time. Only one can be used. Please remove one.");
            return;
        }

        mapModIntegrationWaypointGroup = new MapModIntegrationWaypointGroup(null, mapMod);
        CompassEvents.REGISTER_GROUP.register((collector) -> collector.add(mapModIntegrationWaypointGroup));
        CompassEvents.ENTRY_ADDED.register((ent) -> mapMod.addWaypoint(ent));
        CompassEvents.ENTRY_EDITED.register((ent) -> mapMod.editWaypoint(ent));
        CompassEvents.ENTRY_REMOVED.register((ent) -> mapMod.removeWaypoint(ent));

        mapMod.init(mapModIntegrationWaypointGroup);
    }

    public static void setMapMod(MapIntegration mapMod)
    {
        mapMod.init(mapModIntegrationWaypointGroup);
        IntegrationHandler.mapMod = mapMod;
        mapModIntegrationWaypointGroup.setMapMod(mapMod);

        Constants.LOG.info("Map mod loaded: {}", mapMod.getName());
    }

    public static void initIntegration()
    {
        if (Services.PLATFORM.isModLoaded(JM_MOD_ID))
        {
            initEvents();
        }

        if (Services.PLATFORM.isModLoaded(XAEROS_MOD_ID))
        {
            initEvents();
            setMapMod(new XaerosIntegration());
        }
    }

    public static void tick(@NotNull LocalPlayer player)
    {
        mapMod.tick(player);
    }

    public static void onDisconnect()
    {
        mapMod.onDisconnect();
    }
}
