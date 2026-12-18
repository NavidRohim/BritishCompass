package me.brynview.navidrohim.client.hud.compass.entry.impl.entrygroup;

import me.brynview.navidrohim.BritishCompass;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.renderers.EntryRenderer;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.GroupSettings;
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
            public void drawDecoration(GuiGraphicsExtractor guiGraphicsExtractor, Compass.CompassRenderContext compassRenderContext)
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

    public MapModIntegrationWaypointGroup(@Nullable ResourceKey<Level> level)
    {
        super(level, new GroupSettings().addSetting(WAYPOINTS_IN_COMPASS).addSetting(PINS_IN_MAP));
    }

    @Override
    public void startTick(@NotNull LocalPlayer player, Compass.CompassRenderContext context)
    {
        if (settings.getSetting(WAYPOINTS_IN_COMPASS))
        {
            BritishCompass.getJMIntegration().addWaypointsToCompass(this, player);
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
