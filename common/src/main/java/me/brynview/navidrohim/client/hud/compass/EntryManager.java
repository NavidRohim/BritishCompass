package me.brynview.navidrohim.client.hud.compass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.common.waypoint.Waypoint;
import journeymap.api.v2.common.waypoint.WaypointFactory;
import journeymap.api.v2.common.waypoint.WaypointGroup;
import me.brynview.navidrohim.BritishCompass;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.entry.TimeKeeper;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.PinEntry;
import me.brynview.navidrohim.client.hud.compass.entry.impl.settings.GroupSettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.time.DimensionTime;
import me.brynview.navidrohim.client.hud.compass.entry.impl.time.GameTime;
import me.brynview.navidrohim.client.hud.compass.entry.impl.time.RealTime;
import me.brynview.navidrohim.client.integration.DefaultJMIntegration;
import me.brynview.navidrohim.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/*
Manages persistent entries and the constructors that deserializes them.
 */
public class EntryManager
{

    public static final Map<String, MapCodec<? extends TimeKeeper>> TIMEKEEPER_CODECS = Map.of(
            GameTime.ID, GameTime.CODEC,
            RealTime.ID, RealTime.CODEC,
            DimensionTime.ID, DimensionTime.CODEC
    );

    public static final Map<String, Codec<? extends PinEntry>> PIN_CONSTRUCTORS = new HashMap<>();

    private static final String PATH = "data/%s/".formatted(Constants.MOD_ID);
    // Internal map of all entries and group entries. This is messy and should be changed somehow, but I don't know to what.
    private static final HashMap<String, AbstractEntry> PROVIDERS = new HashMap<>();
    private static final HashMap<String, HashMap<String, AbstractEntry>> PROVIDERS_DIMENSION_SORTED = new HashMap<>();
    private static final HashMap<String, AbstractEntryGroup<? extends AbstractEntry>> PROVIDER_GROUPS = new HashMap<>(); // Only one type of group entry can appear at once
    private static final HashMap<String, Set<AbstractEntryGroup<? extends AbstractEntry>>> PROVIDER_GROUPS_DIMENSION_SORTED = new HashMap<>();


    /*
    Get the current NBT entry cache. Will be the name of the world without spaces if singleplayer, IP of the server if multiplayer.
     */
    private static void ensurePathExistence(File path)
    {
        if (!path.exists() && !path.isDirectory())
        {
            boolean creationSuccess = path.mkdirs();
            if (!creationSuccess)
            {
                Constants.LOG.error("Unable to create directory: {}", path);
            }
        }
    }
    public static Path getCurrentPath()
    {
        Minecraft mc = Minecraft.getInstance();
        File path = new File(PATH);

        ensurePathExistence(path);

        Path nbtPath;
        if (mc.hasSingleplayerServer())
        {
            nbtPath = Path.of(mc.getSingleplayerServer().getWorldPath(LevelResource.DATA) + "/%s/".formatted(Constants.MOD_ID));
            ensurePathExistence(nbtPath.toFile());

            nbtPath = Path.of(mc.getSingleplayerServer().getWorldPath(LevelResource.DATA) + "/%s/pins.nbt".formatted(Constants.MOD_ID));
        } else {
            nbtPath = Path.of(PATH + "%s.nbt".formatted(mc.getCurrentServer().ip));
        }

        return nbtPath;
    }

    /*
    Loads the current worlds / servers entry cache.
     */
    public static void loadPins()
    {
        try
        {
            CompoundTag nbtR = NbtIo.read(getCurrentPath());
            if (nbtR == null) // Will be null if the file doesn't exist
            {
                return;
            }

            String trackedPinId = nbtR.getStringOr("tracked", "none");

            for (Map.Entry<String, Tag> stringTagEntry : nbtR.entrySet())
            {
                String codecName = stringTagEntry.getKey().split("\\.")[0];
                try
                {
                    @Nullable Codec<? extends PinEntry> codecForPin = EntryManager.PIN_CONSTRUCTORS.get(codecName);

                    if (codecForPin != null)
                    {
                        PinEntry decodedPin = codecForPin.parse(NbtOps.INSTANCE, stringTagEntry.getValue()).getOrThrow();
                        addEntry(decodedPin);

                        if (trackedPinId.equals(decodedPin.getId()) && decodedPin.isTracked())
                        {
                            Compass.getInstance().setTrackedPin(decodedPin);
                        } else if (!trackedPinId.equals(decodedPin.getId()) && decodedPin.isTracked())
                        {
                            // Maybe don't reset but set trackedJourney.tracked to `false` and leave other information
                            Constants.LOG.warn("Pin \"{}\" is marked as tracked, but NBT `tracked` value is not pointing to this pin. Resetting pin tracking information.", decodedPin.getId());
                            decodedPin.trackedJourney.reset();
                        }
                    } else if (!stringTagEntry.getKey().equals("tracked")) {
                        Constants.LOG.error("Pin {} has no registered constructor! This is bad!", stringTagEntry.getKey());
                    }
                } catch (NullPointerException | IllegalStateException exc)
                {
                    Constants.LOG.error("Corrupted pin with name {}. Error: {}", stringTagEntry, exc.getMessage());
                    Constants.LOG.error("Continuing without corrupted pin.");
                }
            }
        } catch (IOException exc)
        {
            Constants.LOG.error("Could not read pins for {}. Error: {}", getCurrentPath(), exc.getMessage());
        }
    }

    /*
    Saves the current entries (ONLY entries, not group entries) to file NBT for current world / server.
     */
    public static void savePins()
    {
        // Current entries

        Collection<? extends AbstractEntry> defaultEntries = EntryManager.getAllEntries();

        CompoundTag master = new CompoundTag();
        Compass compass = Compass.getInstance();

        if (compass.getTrackedPin() != null)
        {
            master.putString("tracked", compass.getTrackedPin().getId());
        } else {
            master.putString("tracked", "none");
        }

        for (AbstractEntry entry : defaultEntries)
        {
            if (entry instanceof PinEntry pin && entry.getSettings().isPersistent())
            {
                master.put(entry.getId(), pin.encode());
            } else if (entry.getSettings().isPersistent())
            {
                Constants.LOG.warn("Entry {} is marked as persistent, but has no encoder.", entry.debugString());
            }
        }

        try
        {
            // Write
            NbtIo.write(master, getCurrentPath());
        } catch (IOException e)
        {
            Constants.LOG.error("Could not save pins to persistent storage. Error: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    /*
        Tick all entries and group entries. Responsible for checking expiration as well
         */
    public static void tick(@NotNull LocalPlayer player)
    {
        // check providers
        PROVIDERS.values().removeIf(AbstractEntry::isDead);
        PROVIDERS_DIMENSION_SORTED.forEach((_, innerMap) -> innerMap.values().removeIf(AbstractEntry::isDead));

        PROVIDERS.values().forEach((p) -> p.tick(player));

        // check provider groups
        PROVIDER_GROUPS.values().removeIf(AbstractEntryGroup::hasExpired);
        PROVIDER_GROUPS_DIMENSION_SORTED.forEach((_, innerSet) -> innerSet.removeIf(AbstractEntryGroup::hasExpired));

        PROVIDER_GROUPS.values().forEach((pg) -> pg.tick(player));
    }

    public static Collection<? extends AbstractEntry> getAllEntries()
    {
        return PROVIDERS.values();
    }

    public static Collection<? extends AbstractEntry> getEntriesInDimension(ResourceKey<Level> key)
    {
        return PROVIDERS_DIMENSION_SORTED.computeIfAbsent(key.identifier().toString(), _ -> new HashMap<>()).values();
    }

    public static Set<AbstractEntryGroup<? extends AbstractEntry>> getEntryGroupsInDimension(ResourceKey<Level> key)
    {
        return PROVIDER_GROUPS_DIMENSION_SORTED.computeIfAbsent(key.identifier().toString(), _ -> new HashSet<>());
    }

    public static Set<AbstractEntryGroup<? extends AbstractEntry>> getEntryGroupsInAll()
    {
        return PROVIDER_GROUPS_DIMENSION_SORTED.computeIfAbsent("all",  _ -> new HashSet<>());
    }

    public static HashMap<String, AbstractEntryGroup<? extends AbstractEntry>> getAllGroups()
    {
        return PROVIDER_GROUPS;
    }

    public static void addEntry(AbstractEntry entry)
    {
        String id = entry.getId(); // Check if the entry is a singleton and will not just override an existing singleton.
        if (entry.isSingleton())
        {
            if (!PROVIDERS.containsKey(id) || entry.absoluteSingleton()) // Check if singleton exists, if not, put.
            {
                @Nullable AbstractEntry oldSingleton = PROVIDERS.get(id);
                if (oldSingleton != null)
                {
                    oldSingleton.removed();
                }

                PROVIDERS_DIMENSION_SORTED.computeIfAbsent(entry.getLevel(), _ -> new HashMap<>()).put(id, entry);
                PROVIDERS.put(id, entry);
            }
        } else
        {
            PROVIDERS_DIMENSION_SORTED.computeIfAbsent(entry.getLevel(), _ -> new HashMap<>()).put(id, entry);
            PROVIDERS.put(id, entry);
        }
    }

    public static void removeEntry(AbstractEntry highlightedEntry)
    {
        highlightedEntry.removed();
        PROVIDERS.remove(highlightedEntry.getId());
        PROVIDERS_DIMENSION_SORTED.get(highlightedEntry.getLevel()).remove(highlightedEntry.getId());
    }

    /*
        Adds an entry group
         */
    public static void addEntryGroup(AbstractEntryGroup<?> group)
    {
        PROVIDER_GROUPS.put(group.getType(), group);
        PROVIDER_GROUPS_DIMENSION_SORTED.computeIfAbsent(group.getLevel(), _ -> new HashSet<>()).add(group);
    }

    /*
        Sends endTick to all entries and entry groups. endTick is sent when the entry HUD disappears.
        Cleanup can be done in these end ticks.
         */
    public static void stopTickAll(@NotNull LocalPlayer player)
    {
        PROVIDERS.values().forEach((p) -> p.endTick(player));
        PROVIDER_GROUPS.values().forEach((pg) -> pg.endTick(player));
    }

    public static void clear()
    {
        PROVIDERS.clear();
        PROVIDERS_DIMENSION_SORTED.forEach((_, subMap) -> subMap.clear());

        PROVIDER_GROUPS.values().removeIf((g) -> !g.isBuiltIn());
        PROVIDER_GROUPS_DIMENSION_SORTED.forEach((_, subSet) -> subSet.removeIf((g) -> !g.isBuiltIn()));
    }

    public static void registerPersistentPin(String key, Codec<? extends PinEntry> codec)
    {
        PIN_CONSTRUCTORS.put(key, codec);
    }
}
