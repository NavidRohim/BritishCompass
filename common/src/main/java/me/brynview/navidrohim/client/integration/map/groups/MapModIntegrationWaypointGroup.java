package me.brynview.navidrohim.client.integration.map.groups;

import me.brynview.navidrohim.client.api.entry.compass.CompassContext;
import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.api.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.api.entry.settings.EntrySettings;
import me.brynview.navidrohim.client.api.entry.renderer.EntryRenderer;
import me.brynview.navidrohim.client.api.entry.settings.GroupSettings;
import me.brynview.navidrohim.client.integration.map.MapIntegration;
import me.brynview.navidrohim.client.util.MathHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MapModIntegrationWaypointGroup extends AbstractEntryGroup<MapModIntegrationWaypointGroup.WaypointEntry>
{
    private static final int WAYPOINT_BLIT_SIZE = 8;

    public static final GroupSettings.GroupSetting<Boolean> WAYPOINTS_IN_COMPASS = new GroupSettings.GroupSetting<>("jm_to_compass", true);
    public static final GroupSettings.GroupSetting<Boolean> PINS_IN_MAP = new GroupSettings.GroupSetting<>("compass_to_jm", true);

    public static final class WaypointEntry extends AbstractEntry
    {
        private final @Nullable Identifier icon;

        public final class WaypointEntryRenderer extends EntryRenderer<WaypointEntry>
        {
            public WaypointEntryRenderer(WaypointEntry owner)
            {
                super(owner);
            }

            @Override
            public void drawDecoration(GuiGraphicsExtractor guiGraphicsExtractor, CompassContext compassRenderContext)
            {
                if (icon != null)
                {
                    guiGraphicsExtractor.blit(
                            GuiPipeline.OPAQUE_TEXTURED_BACKGROUND,
                            icon,
                            MathHelper.centerWidthAroundX(WAYPOINT_BLIT_SIZE, screenX), compassRenderContext.getYRowOnCompass(screenYRow),
                            0, 0,
                            WAYPOINT_BLIT_SIZE, WAYPOINT_BLIT_SIZE,
                            WAYPOINT_BLIT_SIZE, WAYPOINT_BLIT_SIZE,
                            owner.highlightColor
                    );
                }
            }

            @Override
            public boolean shouldTakePriority()
            {
                return true;
            }
        }

        public static final EntrySettings settings = new EntrySettings()
                .setShowBackground(false)
                .setShadow(true)
                .setPersistent(false);

        public WaypointEntry(int x, int y, int z, String name, int colour, @Nullable Identifier image, String level)
        {
            super(new Vec3(x, y, z), level, name, colour, settings);
            this.icon = image;
            this.renderer = new WaypointEntryRenderer(this);
        }

        @Override
        public boolean isBuiltIn()
        {
            return true;
        }
    }

    private MapIntegration mapMod;

    public MapModIntegrationWaypointGroup(@Nullable ResourceKey<Level> level, MapIntegration mapMod)
    {
        super(level, new GroupSettings().addSetting(WAYPOINTS_IN_COMPASS).addSetting(PINS_IN_MAP));
        this.mapMod = mapMod;
    }

    public void setMapMod(MapIntegration mapMod)
    {
        this.mapMod = mapMod;
    }

    @Override
    public void startTick(@NotNull LocalPlayer player, CompassContext context)
    {
        if (settings.getSetting(WAYPOINTS_IN_COMPASS))
        {
            mapMod.addWaypointsToCompass(player);
        }
    }

    @Override
    public void endTick(@NotNull LocalPlayer player)
    {
        super.endTick(player);
        this.clearEntries();
    }

    @Override
    public boolean isBuiltIn()
    {
        return true;
    }

    @Override
    public boolean configurableInConfig()
    {
        return true;
    }

    @Override
    public String getType()
    {
        return "waypoint_group";
    }
}
