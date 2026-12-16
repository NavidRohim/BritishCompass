package me.brynview.navidrohim;

import me.brynview.navidrohim.client.integration.NoJMIntegration;
import me.brynview.navidrohim.common.ConfigGetter;
import me.brynview.navidrohim.common.JourneyMapIntegration;
import org.jetbrains.annotations.NotNull;

public class BritishCompass
{
    private static ConfigGetter CONFIG;
    private static JourneyMapIntegration journeyMapIntegration = new NoJMIntegration();
    /*
    Since the config is not present in the common namespace, each mod loader must provide their own config (using YACL, which doesn't have a common JAR).
    Then pass an instance of CommonModConfig to common init so all common code can use it.
     */
    public static void init(@NotNull ConfigGetter config)
    {
        CONFIG = config;
    }

    public static void registerJMIntegration(@NotNull JourneyMapIntegration integration)
    {
        journeyMapIntegration = integration;
    }

    // Config getter
    public static ConfigGetter getConfig()
    {
        return CONFIG;
    }

    public static JourneyMapIntegration getJMIntegration()
    {
        return journeyMapIntegration;
    }
}
