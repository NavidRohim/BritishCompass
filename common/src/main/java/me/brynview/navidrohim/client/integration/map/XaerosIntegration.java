package me.brynview.navidrohim.client.integration.map;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.compass.EntryManager;
import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.integration.map.groups.MapModIntegrationWaypointGroup;
import me.brynview.navidrohim.client.api.entry.settings.GroupSettings;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.HudSession;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.hud.minimap.waypoint.WaypointPurpose;
import xaero.hud.minimap.waypoint.set.WaypointSet;
import xaero.hud.minimap.waypoint.thirdparty.ThirdPartyWaypoints;
import xaero.hud.minimap.world.MinimapWorld;

public class XaerosIntegration implements MapIntegration
{
    private static final Identifier PINS = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pins");

    private MapModIntegrationWaypointGroup group;
    private @Nullable MinimapWorld activeWorld;
    private boolean exportingPins;

    @Override
    public String getName()
    {
        return "Xaeros";
    }

    @Nullable
    private MinimapWorld getCurrentWorld()
    {
        HudSession hud = HudSession.getCurrentSession();
        if (hud == null) return null;

        MinimapSession session = hud.getSession(BuiltInHudModules.MINIMAP);
        if (session == null) return null;

        return session.getWorldManager().getCurrentWorld();
    }

    @Override
    public void tick(LocalPlayer player)
    {
        // Xaero can finish selecting the world after the client join event.
        MinimapWorld world = getCurrentWorld();

        if (world != null && !player.level().dimension().equals(world.getDimId()))
        {
            world = null;
        }

        GroupSettings settings = group.getSettings();
        boolean enabled = settings.enabled.getValue() && settings.getSetting(MapModIntegrationWaypointGroup.PINS_IN_MAP);

        if (world == activeWorld && enabled == enabled)
        {
            return;
        }

        activeWorld = world;
        exportingPins = enabled;

        if (world != null)
        {
            addPinsToMap();
        }
    }

    @Override
    public void onDisconnect()
    {
        activeWorld = null;
    }

    private ThirdPartyWaypoints getOurWaypoints(MinimapWorld world)
    {
        return world.getContainer().getThirdPartyWaypointManager().get(PINS);
    }

    @Override
    public void init(MapModIntegrationWaypointGroup group)
    {
        this.group = group;
    }

    @Override
    public void addWaypoint(AbstractEntry entry)
    {
        if (!exportingPins || activeWorld == null || !activeWorld.getDimId().identifier().toString().equals(entry.getLevel())) return;

        Waypoint entryWaypoint = new Waypoint(
                (int) entry.getPosition().x, (int) entry.getPosition().y, (int) entry.getPosition().z,
                entry.getMarker(), String.valueOf(entry.getMarker().charAt(0)),
                WaypointColor.WHITE,
                WaypointPurpose.NORMAL,
                true
        );

        getOurWaypoints(activeWorld).add(entry.getId(), entryWaypoint);
    }

    @Override
    public void editWaypoint(AbstractEntry entry)
    {
        this.removeWaypoint(entry);
        this.addWaypoint(entry);
        // Having a list of usable colours (WaypointColor) is by far the stupidest part of Xaero's.
    }

    @Override
    public void removeWaypoint(AbstractEntry entry)
    {
        if (activeWorld != null)
        {
            getOurWaypoints(activeWorld).remove(entry.getId());
        }
    }

    @Override
    public void addPinsToMap()
    {
        if (activeWorld == null)
        {
            return;
        }

        getOurWaypoints(activeWorld).clear();
        if (!exportingPins)
        {
            return;
        }

        for (AbstractEntry entry : EntryManager.getEntriesInDimension(activeWorld.getDimId()))
        {
            addWaypoint(entry);
        }
    }

    @Override
    public void addWaypointsToCompass(LocalPlayer localPlayer)
    {
        if (activeWorld == null)
        {
            return;
        }

        WaypointSet waypoints = activeWorld.getCurrentWaypointSet();

        if (waypoints == null)
        {
            return;
        }

        for (Waypoint waypoint : waypoints.getWaypoints())
        {
            if (waypoint.getThirdPartyOrigin() == null || !waypoint.getThirdPartyOrigin().equals(PINS))
            {
                group.addEntry(new MapModIntegrationWaypointGroup.WaypointEntry(waypoint.getX(), waypoint.getY(), waypoint.getZ(), waypoint.getName(), waypoint.getWaypointColor().getHex(), null, group.getLevel()));
            }
        }
    }
}
