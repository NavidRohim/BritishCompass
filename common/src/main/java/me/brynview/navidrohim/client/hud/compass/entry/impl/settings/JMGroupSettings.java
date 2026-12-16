package me.brynview.navidrohim.client.hud.compass.entry.impl.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

public class JMGroupSettings extends GroupSettings
{
    public static final boolean PINS_IN_JM = true;
    public static final boolean WAYPOINTS_IN_COMPASS = true;

    public static final Codec<JMGroupSettings> CODEC = RecordCodecBuilder.create(entrySettingsInstance ->
            entrySettingsInstance.group(
                    Codec.BOOL.fieldOf("enabled").forGetter(JMGroupSettings::getEnabled),
                    Codec.BOOL.optionalFieldOf("pins_in_jm", PINS_IN_JM).forGetter(settings -> settings.pinsInJm.getValue()),
                    Codec.BOOL.optionalFieldOf("waypoints_in_compass", WAYPOINTS_IN_COMPASS).forGetter(settings -> settings.waypointsInCompass.getValue())
            ).apply(entrySettingsInstance, JMGroupSettings::new)
    );

    public final OptionWrapper<Boolean> pinsInJm = OptionWrapper.groupOptionWrapper(PINS_IN_JM, "pins_in_jm");
    public final OptionWrapper<Boolean> waypointsInCompass = OptionWrapper.groupOptionWrapper(WAYPOINTS_IN_COMPASS, "waypoints_in_compass");

    private final List<OptionWrapper<Boolean>> OPTIONS = List.of(enabled, pinsInJm, waypointsInCompass);

    public JMGroupSettings(boolean enabled, boolean pinsInJm, boolean waypointsInCompass)
    {
        super(enabled);
        this.pinsInJm.setValue(pinsInJm);
        this.waypointsInCompass.setValue(waypointsInCompass);
    }

    public JMGroupSettings()
    {
    }

    public boolean getPinsInJm()
    {
        return enabled.getValue() && pinsInJm.getValue();
    }

    public boolean getWaypointsInCompass()
    {
        return enabled.getValue() && waypointsInCompass.getValue();
    }

    @Override
    public List<OptionWrapper<Boolean>> getOptions()
    {
        return OPTIONS;
    }
}
