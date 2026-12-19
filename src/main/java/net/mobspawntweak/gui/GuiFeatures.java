package net.mobspawntweak.gui;

import java.util.ArrayList;
import java.util.List;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.Reference;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.config.Hotkeys;

public class GuiFeatures extends GuiConfigsBase
{
    private static boolean LOGGED_SWITCHER = false;
    private static final int BOOLEAN_WIDTH = 60;
    private static final int KEYBIND_WIDTH = 150;

    private static final int CONFIG_WIDTH = BOOLEAN_WIDTH + 2 + KEYBIND_WIDTH + 2 + 22;

    public GuiFeatures()
    {
        super(10, 52, Reference.MOD_ID, null, "mobspawntweak.gui.title.features", Reference.MOD_VERSION);
        this.setConfigWidth(CONFIG_WIDTH);
    }

    @Override
    protected void buildConfigSwitcher()
    {
        Registry.CONFIG_SCREEN.registerConfigScreenFactory(
                new ModInfo(Reference.MOD_ID, Reference.MOD_NAME, GuiFeatures::new));

        if (LOGGED_SWITCHER == false)
        {
            LOGGED_SWITCHER = true;
            MobSpawnTweakMod.LOGGER.info("Mob Spawn Tweak: registered the config screen for the malilib switcher as '{}'",
                    Reference.MOD_NAME);
        }

        super.buildConfigSwitcher();
    }

    @Override
    public void initGui()
    {
        super.initGui();

        int x = 10;
        int y = 26;

        ButtonGeneric tabZones = new ButtonGeneric(x, y, -1, 20,
                StringUtils.translate("mobspawntweak.gui.tab.zones"));
        this.addButton(tabZones, (button, mouseButton) -> GuiBase.openGui(new GuiZoneManager().setParent(this.getParent())));
        x += tabZones.getWidth() + 2;

        ButtonGeneric tabMobs = new ButtonGeneric(x, y, -1, 20,
                StringUtils.translate("mobspawntweak.gui.tab.mobs"));
        this.addButton(tabMobs, (button, mouseButton) -> GuiBase.openGui(new GuiMobSpawning().setParent(this.getParent())));
        x += tabMobs.getWidth() + 2;

        ButtonGeneric tabGriefing = new ButtonGeneric(x, y, -1, 20,
                StringUtils.translate("mobspawntweak.gui.tab.griefing"));
        this.addButton(tabGriefing, (button, mouseButton) -> GuiBase.openGui(new GuiMobGriefing().setParent(this.getParent())));
        x += tabGriefing.getWidth() + 2;

        ButtonGeneric tabFeatures = new ButtonGeneric(x, y, -1, 20,
                StringUtils.translate("mobspawntweak.gui.tab.features"));
        tabFeatures.setEnabled(false);
        this.addButton(tabFeatures, (button, mouseButton) -> { });
        x += tabFeatures.getWidth() + 2;
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        List<ConfigOptionWrapper> list = new ArrayList<>();

        list.add(new ConfigOptionWrapper(Configs.Generic.SHOW_MOB_HEALTH));
        list.add(new ConfigOptionWrapper(Configs.Generic.COPY_TARGET_UUID));
        list.add(new ConfigOptionWrapper(Configs.Generic.RENDER_ZONE));
        list.add(new ConfigOptionWrapper(StringUtils.translate("mobspawntweak.gui.label.hotkeys")));
        list.add(new ConfigOptionWrapper(Hotkeys.OPEN_GUI));
        list.add(new ConfigOptionWrapper(Configs.Generic.RENDER_COLOR));
        list.add(new ConfigOptionWrapper(Configs.Generic.RENDER_OPACITY));

        return list;
    }
}
