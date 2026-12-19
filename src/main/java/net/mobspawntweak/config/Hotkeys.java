package net.mobspawntweak.config;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import net.mobspawntweak.Reference;

public class Hotkeys
{
    private static final String HOTKEY_KEY = "mobspawntweak.hotkeys";

    public static final ConfigHotkey OPEN_GUI = new ConfigHotkey("openConfigGui", "K,C")
            .apply(HOTKEY_KEY);

    public static final ImmutableList<ConfigHotkey> HOTKEY_LIST = ImmutableList.of(
            OPEN_GUI
    );
}
