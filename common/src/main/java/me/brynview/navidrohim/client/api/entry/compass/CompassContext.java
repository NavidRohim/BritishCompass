package me.brynview.navidrohim.client.api.entry.compass;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.util.MathHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static me.brynview.navidrohim.client.util.GeneralUtils.findOceanFloor;

public final class CompassContext
{
    private static final float BASE_VISIBLE_AMOUNT = 180F;

    // Yaw at the current render pass
    public final float yaw;
    public final Vec3 playerPosition;

    // Compass width scaled with the compass size config value
    private final int compassWidth;
    public final int compassWidthHalf;

    // x coordinate of the compass. Can change due to scaling
    public final int centerX;

    public final int leftX;
    public final int leftContentX;

    public final int rightX;
    public final int rightContentX;

    public final int y;
    public final int contentY;

    public final @NotNull Minecraft mc;
    public final @NotNull LocalPlayer player;
    public final @NotNull Font font;

    private @Nullable String displayableSpeed = null;
    private @Nullable String displayableSpeedVertical = null;

    public final float partialTicks;
    public final int highlightArea;
    private final float zoom;

    public final boolean isTracking;

    public CompassContext(
            int width,
            float highlightArea,
            int x,
            int y,
            float yaw,
            final @NotNull LocalPlayer player,
            float partialTick,
            float zoom,
            boolean isTracking
    )
    {
        this.mc = Minecraft.getInstance();
        this.font = mc.font;
        this.isTracking = isTracking;
        this.player = player;
        this.partialTicks = partialTick;
        this.zoom = zoom;

        this.compassWidth = width;
        this.compassWidthHalf = compassWidth / 2;

        this.centerX = x;
        this.leftX = centerX - compassWidthHalf;
        this.leftContentX = leftX - 8;

        this.rightX = centerX + compassWidthHalf;
        this.rightContentX = rightX + 13;

        this.y = y;
        this.contentY = y + Constants.LINE_HEIGHT_HALVED;

        this.yaw = yaw;
        this.playerPosition = mc.gameRenderer.mainCamera().position();
        this.highlightArea = (int) highlightArea;
    }

    public String calculateDisplayableSpeed(Entity speedForEntity, boolean includeVerticalVector)
    {
        double speedBlocksPerTick;
        if (!includeVerticalVector)
        {
            speedBlocksPerTick = speedForEntity.getDeltaMovement().horizontalDistance();
        } else
        {
            speedBlocksPerTick = speedForEntity.getDeltaMovement().length();
        }

        double speedBlocksPerSecond = speedBlocksPerTick * 20;

        return speedBlocksPerSecond <= 100D ? (int) speedBlocksPerSecond + "m/s" : "Slow down mate.";
    }

    public String getDisplayableSpeed()
    {
        if (displayableSpeed == null)
        {
            this.displayableSpeed = calculateDisplayableSpeed(player.getVehicle() == null ? player : player.getVehicle(), false);
        }

        return displayableSpeed;
    }

    public String getDepthBelow(Entity entity)
    {
        return ((int) playerPosition.y) - findOceanFloor(entity) + "m";
    }

    public String getDisplayableSpeedVertical()
    {
        if (displayableSpeedVertical == null)
        {
            this.displayableSpeedVertical = calculateDisplayableSpeed(player.getVehicle() == null ? player : player.getVehicle(), true);
        }

        return displayableSpeedVertical;
    }

    public String getActualDegreesFromYaw()
    {
        return (Mth.wrapDegrees((int) yaw) + 180) % 360 + "°";
    }

    public int centerStringAroundX(String str, int xPlacement)
    {
        return MathHelper.centerWidthAroundX(font.width(str), xPlacement);
    }

    public boolean isXHighlightable(int x)
    {
        return x <= centerX + highlightArea && x >= centerX - highlightArea;
    }

    public int getAngleX(float angle)
    {
        return getAngleX(angle, true);
    }

    public int getAngleX(double angle, boolean shouldDisappearWhenOOB)
    {
        // Text is centered at the center of the screen. aDist is used as an offset
        // Return an int between -180 and +180 (360)
        // yaw: float between 0.0 and 360.0
        // angle: float between 0 and 270
        // aDist example: (yaw = 90, angle = 0) aDist = angle - yaw = -90
        float amountOnCompass = BASE_VISIBLE_AMOUNT / zoom;
        double aDist = Mth.wrapDegrees(angle - yaw) * (compassWidth / amountOnCompass);
        double csx = centerX + aDist;

        // Make sure text is not rendered past the compass bounds
        if (Math.abs(aDist) < compassWidthHalf)
        {
            return Math.toIntExact(Math.round(csx)); // x will be center of the screen. aDist is the offset where to render text
        }

        // If element should stay on right edge of compass
        if (!shouldDisappearWhenOOB && (aDist >= compassWidthHalf))
        {
            return centerX + compassWidthHalf;
        } else if (!shouldDisappearWhenOOB && aDist <= -compassWidthHalf) // Same but left edge
        {
            return centerX - compassWidthHalf;
        }

        // Return max int to make sure whatever is going out of bounds fucks right off so we don't see it
        return Integer.MAX_VALUE;
    }

    // Y funcs

    public int getYRowOnCompass(double row)
    {
        return getYRowOnCompass(row, 1);
    }

    public int getYRowOnCompass(double row, float scale)
    {
        // Could this be cached? And if so, would it be faster?
        return (int) (y + (scale * font.lineHeight * row));
    }

    public int getYOnRowCentered(float row, int height)
    {
        return getYRowOnCompass(row) - (height / 4);
    }

    public int getXFromPosition(Vec3 position, boolean disappearWhenOutOfBounds)
    {
        double angleRelativeToPosition = MathHelper.angleFromPos(position, playerPosition);
        return getAngleX(angleRelativeToPosition, disappearWhenOutOfBounds);
    }
}
