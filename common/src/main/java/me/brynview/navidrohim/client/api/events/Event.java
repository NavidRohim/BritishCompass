package me.brynview.navidrohim.client.api.events;

import java.util.function.Consumer;

@FunctionalInterface
public interface Event<T>
{
    void register(Consumer<T> listener);
}
