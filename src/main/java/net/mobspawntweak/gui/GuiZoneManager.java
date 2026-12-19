package net.mobspawntweak.gui;

import java.util.List;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ButtonOnOff;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.data.SpawnZone;
import net.mobspawntweak.data.ZoneManager;
import net.mobspawntweak.gui.widgets.WidgetListZones;
import net.mobspawntweak.gui.widgets.WidgetZoneEntry;

public class GuiZoneManager extends GuiListBase<SpawnZone, WidgetZoneEntry, WidgetListZones>
{
    public GuiZoneManager()
    {
        super(10, 80);

        this.title = StringUtils.translate("mobspawntweak.gui.title.zones");
    }

    @Override
    protected int getBrowserWidth()
    {
        return this.getScreenWidth() - 20;
    }

    @Override
    protected int getBrowserHeight()
    {
        return this.getScreenHeight() - this.getListY() - 6;
    }

    @Override
    public void initGui()
    {
        ZoneManager.INSTANCE.ensureLoaded(MinecraftClient.getInstance());

        super.initGui();

        this.createTopBar();

        if (this.getListWidget() != null)
        {
            this.getListWidget().refreshEntries();
        }
    }

    private void createTopBar()
    {
        int x = 10;
        int y = 26;

        ButtonGeneric tabZones = new ButtonGeneric(x, y, -1, 20, StringUtils.translate("mobspawntweak.gui.tab.zones"));
        tabZones.setEnabled(false);
        this.addButton(tabZones, (button, mouseButton) -> { });
        x += tabZones.getWidth() + 2;

        ButtonGeneric tabMobs = new ButtonGeneric(x, y, -1, 20, StringUtils.translate("mobspawntweak.gui.tab.mobs"));
        this.addButton(tabMobs, (button, mouseButton) -> GuiBase.openGui(new GuiMobSpawning().setParent(this.getParent())));
        x += tabMobs.getWidth() + 2;

        ButtonGeneric tabGriefing = new ButtonGeneric(x, y, -1, 20, StringUtils.translate("mobspawntweak.gui.tab.griefing"));
        this.addButton(tabGriefing, (button, mouseButton) -> GuiBase.openGui(new GuiMobGriefing().setParent(this.getParent())));
        x += tabGriefing.getWidth() + 2;

        ButtonGeneric tabFeatures = new ButtonGeneric(x, y, -1, 20, StringUtils.translate("mobspawntweak.gui.tab.features"));
        this.addButton(tabFeatures, (button, mouseButton) ->
        {
            GuiBase.openGui(new GuiFeatures().setParent(this.getParent()));
        });
        x += tabFeatures.getWidth() + 2;

        y += 26;

        ButtonOnOff masterButton = new ButtonOnOff(10, y, -1, false,
                "mobspawntweak.gui.button.master", Configs.Generic.PREVENT_ALL.getBooleanValue());
        this.addButton(masterButton, (button, mouseButton) ->
        {
            Configs.Generic.PREVENT_ALL.toggleBooleanValue();
            masterButton.updateDisplayString(Configs.Generic.PREVENT_ALL.getBooleanValue());
            Configs.saveToFile();
        });

        int renderX = masterButton.getX() + masterButton.getWidth() + 6;
        ButtonOnOff renderButton = new ButtonOnOff(renderX, y, -1, false,
                "mobspawntweak.gui.button.render", Configs.Generic.RENDER_ZONE.getBooleanValue());
        this.addButton(renderButton, (button, mouseButton) ->
        {
            Configs.Generic.RENDER_ZONE.toggleBooleanValue();
            renderButton.updateDisplayString(Configs.Generic.RENDER_ZONE.getBooleanValue());
            Configs.saveToFile();
        });

        ButtonGeneric addButton = new ButtonGeneric(this.getScreenWidth() - 10, y, -1, true,
                StringUtils.translate("mobspawntweak.gui.button.add_zone"));
        this.addButton(addButton, (button, mouseButton) -> this.addZone());

        this.setListPosition(10, y + 26);
        this.reCreateListWidget();
    }

    private void addZone()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (ZoneManager.getWorldFile(mc) == null)
        {
            InfoUtils.printActionbarMessage("mobspawntweak.message.no_world");
            return;
        }

        ZoneManager.INSTANCE.ensureLoaded(mc);

        BlockPos pos = mc.player != null ? mc.player.getBlockPos() : new BlockPos(0, 64, 0);
        List<SpawnZone> zones = ZoneManager.INSTANCE.getZones();
        SpawnZone zone = new SpawnZone(StringUtils.translate("mobspawntweak.gui.default_zone_name", zones.size() + 1),
                pos, 32.0);

        if (mc.world != null)
        {
            zone.setDimension(mc.world.getRegistryKey().getValue().toString());
        }

        ZoneManager.INSTANCE.addZone(zone);
        Configs.saveToFile();

        if (this.getListWidget() != null)
        {
            this.getListWidget().refreshEntries();
        }
    }

    @Override
    protected WidgetListZones createListWidget(int listX, int listY)
    {
        return new WidgetListZones(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), 0, null);
    }
}
