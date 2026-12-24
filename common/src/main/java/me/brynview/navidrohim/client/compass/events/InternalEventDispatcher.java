package me.brynview.navidrohim.client.compass.events;

import com.mojang.serialization.Codec;
import me.brynview.navidrohim.client.api.entry.AbstractEntry;
import me.brynview.navidrohim.client.api.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.api.events.CompassEvents;
import me.brynview.navidrohim.client.api.events.Event;
import me.brynview.navidrohim.client.compass.entry.impl.pins.PinEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class InternalEventDispatcher<T>
{

    public static final InternalEventDispatcher<AbstractEntry> ENTRY_ADDED = new InternalEventDispatcher<>();
    public static final InternalEventDispatcher<AbstractEntry> ENTRY_EDITED = new InternalEventDispatcher<>();
    public static final InternalEventDispatcher<AbstractEntry> ENTRY_REMOVED = new InternalEventDispatcher<>();

    public static final InternalEventDispatcher<CompassEvents.Collector<AbstractEntryGroup<?>>> GROUP_REGISTER = new InternalEventDispatcher<>();
    public static final InternalEventDispatcher<CompassEvents.Collector<CompassEvents.IdAndCodec<? extends PinEntry>>> ENTRY_REGISTER = new InternalEventDispatcher<>();

    private final List<Consumer<T>> listeners = new ArrayList<>();

    public Event<T> event()
    {
        return listeners::add;
    }

    public void fire(T value)
    {
        for (Consumer<T> listener : listeners)
        {
            listener.accept(value);
        }
    }
}
