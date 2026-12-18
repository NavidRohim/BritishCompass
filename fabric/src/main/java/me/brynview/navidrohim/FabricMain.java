package me.brynview.navidrohim;

import me.brynview.navidrohim.client.config.DefaultConfig;
import me.brynview.navidrohim.common.config.FabricConfig;
import me.brynview.navidrohim.common.config.FabricConfigSerializer;
import me.brynview.navidrohim.platform.Services;
import me.brynview.navidrohim.client.config.ConfigGetter;
import net.fabricmc.api.ModInitializer;

public class FabricMain implements ModInitializer {

    public static boolean hasYacl = false;

    @Override
    public void onInitialize() {
        ConfigGetter configToUse = initConfig();

        // events
        BritishCompass.init(configToUse);
    }

    private ConfigGetter initConfig()
    {
        if (Services.PLATFORM.isModLoaded(Constants.YACL_MOD_ID))
        {
            FabricConfigSerializer.HANDLER.load();
            hasYacl = true;
            return new FabricConfig();
        }
        return new DefaultConfig();
    }
}
