package me.brynview.navidrohim.client.integration.map;

import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.common.JourneyMapPlugin;
import journeymap.api.v2.common.event.ClientEventRegistry;
import journeymap.api.v2.common.waypoint.Waypoint;
import journeymap.api.v2.common.waypoint.WaypointFactory;
import journeymap.api.v2.common.waypoint.WaypointGroup;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.compass.EntryManager;
import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.integration.map.groups.MapModIntegrationWaypointGroup;
import me.brynview.navidrohim.client.integration.IntegrationHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

@JourneyMapPlugin(apiVersion = "2.0.0")
public class JourneyMapIntegration implements IClientPlugin, MapIntegration
{
    private static final Component PINS_GROUP_DESC = Component.translatable("br.integration.jm.pins_group.description");
    private static final String GUID_KEY = "guid";
    private IClientAPI api;
    private MapModIntegrationWaypointGroup waypointGroup;

    @Override
    public String getName()
    {
        return "JourneyMap";
    }

    private boolean isActive()
    {
        return IntegrationHandler.mapModIntegrationWaypointGroup.getSettings().enabled.getValue() && IntegrationHandler.mapModIntegrationWaypointGroup.getSettings().getSetting(MapModIntegrationWaypointGroup.PINS_IN_MAP);
    }

    @Nullable
    private Waypoint getWaypoint(AbstractEntry entry)
    {
        // To be honest, the GUID does not need to be persistent because a new waypoint is made every game session, it could just be stored as a member variable.
        String guid = entry.getCustomData(GUID_KEY);
        return api.getWaypoint(Constants.MOD_ID, guid);
    }

    @Override
    public String getModId()
    {
        return Constants.MOD_ID;
    }

    @Override
    public void initialize(final @NonNull IClientAPI jmClientApi)
    {
        this.api = jmClientApi;
        IntegrationHandler.setMapMod(this);
        ClientEventRegistry.MAPPING_EVENT.subscribe(Constants.MOD_ID, (_) -> addPinsToMap());
    }

    @Override
    public void init(MapModIntegrationWaypointGroup group)
    {
        this.waypointGroup = group;
    }

    @Override
    public void addWaypoint(AbstractEntry entry)
    {
        if (isActive())
        {
            @Nullable WaypointGroup pinWaypointGroup = api.getWaypointGroupByName(Constants.MOD_ID, IntegrationHandler.JM_PIN_GROUP_NAME);
            Waypoint pinWaypoint = WaypointFactory.createWaypoint(Constants.MOD_ID, BlockPos.containing(entry.getPosition()), entry.getLevel(), false);
            pinWaypoint.setColor(entry.getHighlightColor());
            pinWaypoint.setName(entry.getMarker());

            @Nullable Identifier entrySprite = entry.getRenderer().sprite();

            if (entrySprite != null)
            {
                // JourneyMap loads the PNG directly, bypassing the GUI sprite atlas.
                pinWaypoint.setIconIdentifier(entrySprite.withPrefix("textures/gui/sprites/").withSuffix(".png"));
            }

            if (pinWaypointGroup != null)
            {
                pinWaypointGroup.addWaypoint(pinWaypoint);
            } else {
                Constants.LOG.warn("Pins group is missing within JM! This is weird! Adding to default.");
                api.addWaypoint(Constants.MOD_ID, pinWaypoint);
            }

            entry.setCustomData(GUID_KEY, pinWaypoint.getGuid());
        }
    }

    @Override
    public void editWaypoint(AbstractEntry entry)
    {
        if (isActive())
        {
            Waypoint pinWaypoint = getWaypoint(entry);
            if (pinWaypoint != null)
            {
                pinWaypoint.setColor(entry.getHighlightColor());
                pinWaypoint.setName(entry.getMarker());
                entry.setCustomData(GUID_KEY, pinWaypoint.getGuid());
            }
        }
    }

    @Override
    public void removeWaypoint(AbstractEntry entry)
    {
        if (isActive())
        {
            @Nullable Waypoint pinWaypoint = getWaypoint(entry);
            if (pinWaypoint != null)
            {
                api.removeWaypoint(Constants.MOD_ID, pinWaypoint);
            }
        }
    }

    @Override
    public void addPinsToMap()
    {
        api.removeAllWaypoints(Constants.MOD_ID);
        api.removeWaypointGroups(Constants.MOD_ID, true);

        if (isActive())
        {
            WaypointGroup pinWaypointGroup = WaypointFactory.createWaypointGroup(Constants.MOD_ID, IntegrationHandler.JM_PIN_GROUP_NAME);
            pinWaypointGroup.setDescription(PINS_GROUP_DESC.getString());
            pinWaypointGroup.setPersistent(false);
            api.addWaypointGroup(pinWaypointGroup);

            for (AbstractEntry allEntry : EntryManager.getAllEntries())
            {
                addWaypoint(allEntry);
            }
        }
    }

    @Override
    public void addWaypointsToCompass(LocalPlayer player)
    {
        for (Waypoint waypoint : api.getAllWaypoints(player.level().dimension()))
        {
            if (!waypoint.getModId().equals(Constants.MOD_ID))
            {
                this.waypointGroup.addEntry(new MapModIntegrationWaypointGroup.WaypointEntry(waypoint.getX(), waypoint.getY(), waypoint.getZ(), waypoint.getName(), waypoint.getIconColor(), waypoint.getIconIdentifier(), this.waypointGroup.getLevel()));
            }
        }
    }
}
