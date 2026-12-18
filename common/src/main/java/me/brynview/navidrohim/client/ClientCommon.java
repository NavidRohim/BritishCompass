package me.brynview.navidrohim.client;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import journeymap.api.v2.client.event.MappingEvent;
import me.brynview.navidrohim.BritishCompass;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.EntryManager;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.entrygroup.MapModIntegrationWaypointGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.entrygroup.MapEntryGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.entrygroup.VehicleEntryGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.DeathPin;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.LastSleptBedPin;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.PinEntry;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.TimedPin;
import me.brynview.navidrohim.client.integration.map.XaerosIntegration;
import me.brynview.navidrohim.client.keybinds.KeyHandler;
import me.brynview.navidrohim.platform.Services;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ClientCommon
{
    public static Compass compass;

    public static final SoundEvent SCROLL = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "scroll"));
    public static final DataComponentType<Boolean> HAS_REACHED = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "has_reached"),
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).build()
    );
    public static final DataComponentType<Boolean> PLACED_PIN = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "placed_pin"),
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).build()
    );
    public static MapModIntegrationWaypointGroup smartWaypointGroup;

    public static void init()
    {
        compass = Compass.init();

        EntryManager.registerPersistentPin(PinEntry.PIN_ID, PinEntry.CODEC);
        EntryManager.registerPersistentPin(TimedPin.PIN_ID, TimedPin.CODEC);
        EntryManager.registerPersistentPin(DeathPin.PIN_ID, DeathPin.CODEC);
        EntryManager.registerPersistentPin(LastSleptBedPin.PIN_ID, LastSleptBedPin.CODEC);
    }

    public static void initNativeEntryGroups()
    {
        EntryManager.addEntryGroup(new MapEntryGroup(Level.OVERWORLD));
        EntryManager.addEntryGroup(new VehicleEntryGroup(null));

        if (Services.PLATFORM.isJMLoaded())
        {
            smartWaypointGroup = new MapModIntegrationWaypointGroup(null);
            EntryManager.addEntryGroup(smartWaypointGroup);
        } else if (Services.PLATFORM.isModLoaded("xaerominimap"))
        {
            smartWaypointGroup = new MapModIntegrationWaypointGroup(null);
            EntryManager.addEntryGroup(smartWaypointGroup);
            BritishCompass.registerMapIntegration(new XaerosIntegration());
        }

        JsonObject savedSettings = BritishCompass.getConfig().getAllGroupSettings();
        savedSettings.entrySet().forEach(entry ->
        {
            AbstractEntryGroup<?> group = EntryManager.getAllGroups().get(entry.getKey());
            if (group == null)
            {
                Constants.LOG.info("No registered smart group for saved settings '{}'", entry.getKey());
            }
            else if (group.configurableInConfig())
            {
                group.loadSettings(entry.getValue());
            }
        });
    }

    public static void mappingStart(MappingEvent ignored)
    {
        BritishCompass.getJMIntegration().addPinsToMap();
    }

    public static void tickClient(@NotNull LocalPlayer player)
    {
        BritishCompass.getJMIntegration().tick(player);
        Compass.getInstance().tick(player);
        KeyHandler.tick();
    }

    /*
    Call then when the client level changes (transferring dimension, loading into a world or server)
     */
    public static void joinServerEvent()
    {
        Compass.prepareAndLoad();
    }

    public static void leaveServerEvent()
    {
        BritishCompass.getJMIntegration().onDisconnect();
        Compass.cleanupAndReset();
    }

    public static boolean scrollEvent(boolean scrollingUp, boolean scrollingDown)
    {
        if (KeyHandler.ZOOM_MODIFIER.isDown())
        {
            if (scrollingUp) // scroll up
            {
                Compass.getInstance().displayZoom(1);
            } else if (scrollingDown) {
                Compass.getInstance().displayZoom(-1);
            }
            return true;
        }
        return false;
    }

}
