package me.brynview.navidrohim.client.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.brynview.navidrohim.FabricMain;
import me.brynview.navidrohim.client.screen.NoConfigScreen;
import org.jspecify.annotations.NonNull;

/*
Separate class, again to avoid classloading if ModMenu isn't installed
 */
public class FabricClientConfig implements ModMenuApi
{
    @Override
    public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory()
    {
        return !FabricMain.hasYacl ? NoConfigScreen::fromScreen : FabricClientConfigScreen::getConfigScreen;
    }
}
