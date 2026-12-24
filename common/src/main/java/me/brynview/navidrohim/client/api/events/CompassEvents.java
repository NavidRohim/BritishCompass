package me.brynview.navidrohim.client.api.events;

import com.mojang.serialization.Codec;
import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.api.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.compass.entry.impl.pins.PinEntry;
import me.brynview.navidrohim.client.compass.events.InternalEventDispatcher;

public class CompassEvents
{
    public static final Event<AbstractEntry> ENTRY_ADDED = InternalEventDispatcher.ENTRY_ADDED.event();
    public static final Event<AbstractEntry> ENTRY_REMOVED = InternalEventDispatcher.ENTRY_REMOVED.event();
    public static final Event<AbstractEntry> ENTRY_EDITED = InternalEventDispatcher.ENTRY_EDITED.event();

    public static final Event<Collector<IdAndCodec<? extends PinEntry>>> REGISTER_ENTRY = InternalEventDispatcher.ENTRY_REGISTER.event();
    public static final Event<Collector<AbstractEntryGroup<?>>> REGISTER_GROUP = InternalEventDispatcher.GROUP_REGISTER.event();

    @FunctionalInterface
    public interface Collector<T>
    {
        void add(T ins);
    }

    public record IdAndCodec<C>(String id, Codec<C> codec) {}
}
