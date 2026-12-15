package me.brynview.navidrohim.client.hud.compass.entry.impl.settings;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public class OptionWrapper<T>
{
    private T value;
    private final Tooltip optionDescription;
    private final Component optionDescriptionComponent;
    private final Component optionDisplayName;

    public OptionWrapper(T value, String optionName, String type)
    {
        this.value = value;
        this.optionDescriptionComponent = Component.translatable("br." + type + "." + optionName + ".description");
        this.optionDisplayName = Component.translatable("br." + type + "." + optionName + ".name");
        this.optionDescription = Tooltip.create(optionDescriptionComponent);
    }

    public T getValue()
    {
        return value;
    }

    public void setValue(T value)
    {
        this.value = value;
    }

    public Tooltip getOptionDescription()
    {
        return optionDescription;
    }

    public Component getOptionDescriptionComponent()
    {
        return optionDescriptionComponent;
    }

    public Component getOptionDisplayName()
    {
        return optionDisplayName;
    }

    public static <T> OptionWrapper<T> pinOptionWrapper(T value, String optionName)
    {
        return new OptionWrapper<>(value, optionName, "pin_options");
    }

    public static <T> OptionWrapper<T> groupOptionWrapper(T value, String optionName)
    {
        return new OptionWrapper<>(value, optionName, "group_options");
    }

    @Override
    public String toString()
    {
        return optionDisplayName.getString() + "=" + value;
    }
}
