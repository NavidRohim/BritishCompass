package me.brynview.navidrohim.client.hud.compass.entry.impl.settings;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.security.Provider;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class OptionWrapper<T>
{
    private T value;
    private final Tooltip optionDescription;
    private final Component optionDescriptionComponent;
    private final Component optionDisplayName;

    private final @Nullable Consumer<T> setter;
    private final @Nullable Supplier<T> getter;

    public OptionWrapper(T value, String optionName, String type, @Nullable Consumer<T> setter, @Nullable Supplier<T> getter)
    {
        this.value = value;
        this.optionDescriptionComponent = Component.translatable("br." + type + "." + optionName + ".description");
        this.optionDisplayName = Component.translatable("br." + type + "." + optionName + ".name");
        this.optionDescription = Tooltip.create(optionDescriptionComponent);

        this.setter = setter;
        this.getter = getter;
    }

    public T getValue()
    {
        return getter != null ? getter.get() : value;
    }

    public void setValue(T value)
    {
        if (setter != null)
        {
            setter.accept(value);
        } else {
            this.value = value;
        }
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
        return new OptionWrapper<>(value, optionName, "pin_options", null, null);
    }

    public static <T> OptionWrapper<T> groupOptionWrapper(T value, String optionName, Map<String, T> valueHolder)
    {
        return new OptionWrapper<>(value, optionName, "group_options", (v) -> valueHolder.replace(optionName, v), () -> valueHolder.get(optionName));
    }

    public static <T> OptionWrapper<T> groupOptionWrapper(T value, String optionName)
    {
        return new OptionWrapper<>(value, optionName, "group_options", null, null);
    }

    @Override
    public String toString()
    {
        return optionDisplayName.getString() + "=" + value;
    }
}
