package me.brynview.navidrohim.client;

import dev.isxander.zoomify.Zoomify;
import me.brynview.navidrohim.BritishCompass;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.api.events.CompassEvents;
import me.brynview.navidrohim.client.compass.Compass;
import me.brynview.navidrohim.client.compass.EntryManager;
import me.brynview.navidrohim.client.compass.entry.impl.pins.DeathPin;
import me.brynview.navidrohim.client.compass.entry.impl.pins.LastSleptBedPin;
import me.brynview.navidrohim.client.compass.entry.impl.pins.PinEntry;
import me.brynview.navidrohim.client.compass.entry.impl.pins.TimedPin;
import me.brynview.navidrohim.client.compass.events.InternalEventDispatcher;
import me.brynview.navidrohim.client.integration.IntegrationHandler;
import me.brynview.navidrohim.client.keybinds.KeyHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

public class FabricMainClient implements ClientModInitializer
{

    @Override
    public void onInitializeClient()
    {
        CompassEvents.REGISTER_ENTRY.register((IdAndCCollector) -> {
            IdAndCCollector.add(new CompassEvents.IdAndCodec<>(PinEntry.PIN_ID, PinEntry.CODEC));
            IdAndCCollector.add(new CompassEvents.IdAndCodec<>(TimedPin.PIN_ID, TimedPin.CODEC));
            IdAndCCollector.add(new CompassEvents.IdAndCodec<>(DeathPin.PIN_ID, DeathPin.CODEC));
            IdAndCCollector.add(new CompassEvents.IdAndCodec<>(LastSleptBedPin.PIN_ID, LastSleptBedPin.CODEC));
        });
        HudElementRegistry.addFirst(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "compass_hud"), this.compassHudLayer());

        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> ClientCommon.leaveServerEvent());
        ClientPlayConnectionEvents.JOIN.register((_, _, _) -> ClientCommon.joinServerEvent());
        // Client packet registry

        // For loading compass entries
        // For ticking compass and what the compass relies on (TimeMethods, entry ticking)
        ClientTickEvents.START_LEVEL_TICK.register((_) -> {
            Float zoom = 1f;
            if (FabricLoader.getInstance().isModLoaded(Constants.ZOOMIFY_MOD_ID))
            {
                zoom = Zoomify.getZoomDivisor(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks());
            }
            LocalPlayer player = Minecraft.getInstance().player;
            ClientCommon.tickClient(player, zoom);
        });
        ClientLifecycleEvents.CLIENT_STARTED.register((_) ->
        {
            IntegrationHandler.initIntegration();
            ClientCommon.initNativeEntryGroups();
        });
        InternalEventDispatcher.ENTRY_REGISTER.fire((idAndCodec) ->
        {
            EntryManager.registerPersistentPin(idAndCodec.id(), idAndCodec.codec());
            Constants.LOG.info("Registered pin: {}", idAndCodec.id());
        });
        initKeybinds();

        ClientCommon.init();
    }


    private HudElement compassHudLayer()
    {
        return (gpu) ->
        {
            Minecraft mc = Minecraft.getInstance();
            int scaledWidth = mc.getWindow().getGuiScaledWidth();
            int scaledHeight = mc.getWindow().getGuiScaledHeight();

            int cy = scaledHeight - (int) (((float) BritishCompass.getConfig().getCompassY() / 100f) * (float) scaledHeight); // All these float are dumb;
            int cx = scaledWidth / 2;
            int cw = (int) (((float) BritishCompass.getConfig().getCompassSize() / 100f) * (float) scaledWidth); // All these float are dumb

            if (mc.gui.screen() == null)
            {
                Compass.getInstance().draw(gpu, cw, cx, cy, false, true);
            }
        };
    }

    private void initKeybinds()
    {
        KeyMappingHelper.registerKeyMapping(KeyHandler.ENTRY_HUD_KEY);
        KeyMappingHelper.registerKeyMapping(KeyHandler.ZOOM_MODIFIER);

        for (KeyHandler.KeybindWrapper keybindWrapper : KeyHandler.KEYBIND_WRAPPERS)
        {
            KeyMappingHelper.registerKeyMapping(keybindWrapper.keybind);
        }
    }
}
