package net.mobspawntweak.event;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import net.mobspawntweak.Reference;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.config.Hotkeys;

public class InputHandler implements IKeybindProvider
{
    private static final InputHandler INSTANCE = new InputHandler();

    private InputHandler() { }

    public static InputHandler getInstance()
    {
        return INSTANCE;
    }

    @Override
    public void addKeysToMap(IKeybindManager manager)
    {
        for (IHotkey hotkey : Hotkeys.HOTKEY_LIST)
        {
            manager.addKeybindToMap(hotkey.getKeybind());
        }

        manager.addKeybindToMap(Configs.Generic.RENDER_ZONE.getKeybind());
        manager.addKeybindToMap(Configs.Generic.SHOW_MOB_HEALTH.getKeybind());
        manager.addKeybindToMap(Configs.Generic.COPY_TARGET_UUID.getKeybind());
    }

    @Override
    public void addHotkeys(IKeybindManager manager)
    {
        manager.addHotkeysForCategory(Reference.MOD_NAME, "mobspawntweak.hotkeys.category.generic",
                Hotkeys.HOTKEY_LIST);

        manager.addHotkeysForCategory(Reference.MOD_NAME, "mobspawntweak.hotkeys.category.generic",
                ImmutableList.of(Configs.Generic.RENDER_ZONE, Configs.Generic.SHOW_MOB_HEALTH,
                        Configs.Generic.COPY_TARGET_UUID));
    }
}
