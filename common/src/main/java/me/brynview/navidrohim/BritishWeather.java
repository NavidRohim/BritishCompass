package me.brynview.navidrohim;

import me.brynview.navidrohim.common.CommonConfig;
import org.jetbrains.annotations.NotNull;

public class BritishWeather
{
    private static CommonConfig CONFIG;

    /*
    Since the config is not present in the common namespace, each mod loader must provide their own config (using YACL, which doesn't have a common JAR).
    Then pass an instance of CommonModConfig to common init so all common code can use it.
     */
    public static void init(@NotNull CommonConfig config)
    {
        CONFIG = config;
    }

    // Config getter
    public static CommonConfig getConfig()
    {
        return CONFIG;
    }
}