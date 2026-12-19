package me.brynview.navidrohim.client.api.events;

@FunctionalInterface
public interface Collector<T>
{
    void add(T ins);
}
