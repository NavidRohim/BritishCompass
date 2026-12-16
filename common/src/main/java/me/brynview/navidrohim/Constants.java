package me.brynview.navidrohim;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {

    public static final String MOD_ID = "britishcompass";
    public static final String MOD_NAME = "British Compass";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    public static final String YACL_MOD_ID = "yet_another_config_lib_v3";
    public static final String JM_MOD_ID = "journeymap";
    public static final String JM_PIN_GROUP_NAME = "Pins";

    // This value is Minecraft.font.lineHeight, halved, and rounded down. I don't think the value ever changes so this is here.
    // Maybe in the future it will be glaringly obvious why I shouldn't hardcode this value.
    // later note: why the fuck is Font.lineHeight not static? It is marked as final.
    public static final int LINE_HEIGHT = 9;
    public static final int LINE_HEIGHT_HALVED = LINE_HEIGHT / 2;
    public static final float NANOS_TO_SECONDS_MAGIC =  1_000_000_000.0F;

    public static final class DefaultConfigValues
    {
        public static final String modConfigFile = "%s.json5".formatted(Constants.MOD_ID);
        public static final boolean debug = false;

        public static final boolean shouldRenderCompass = true;
        public static final boolean shouldRenderHeading = false;
        public static final boolean shouldShowEntitiesOnCompass = true;
        public static final boolean shouldShowBuiltinObjectives = true;
        public static final boolean shouldShowPinBackground = true;
        public static final boolean shouldShowKeyHelper = true;

        public static final int entityDetectionDistance = 25;
        public static final int compassSize = 35;
        public static final int compassY = 96;

    }

    public static void debug(String msg, Object... args)
    {
        if (BritishCompass.getConfig().debug())
        {
            Constants.LOG.info(msg, args);
        }
    }
}