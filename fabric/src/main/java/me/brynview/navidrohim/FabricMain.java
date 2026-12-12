package me.brynview.navidrohim;

import me.brynview.navidrohim.common.DefaultConfig;
import me.brynview.navidrohim.common.config.FabricConfig;
import me.brynview.navidrohim.common.config.FabricConfigSerializer;
import me.brynview.navidrohim.platform.Services;
import me.brynview.navidrohim.common.CommonConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class FabricMain implements ModInitializer {

    public static boolean hasYacl = false;

    @Override
    public void onInitialize() {
        CommonConfig configToUse = initConfig();

        // events
        BritishWeather.init(configToUse);
    }

    private CommonConfig initConfig()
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
