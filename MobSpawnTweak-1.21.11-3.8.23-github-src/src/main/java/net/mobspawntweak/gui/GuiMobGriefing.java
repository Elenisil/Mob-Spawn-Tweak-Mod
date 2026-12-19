package net.mobspawntweak.gui;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.text.Text;
import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.gui.widgets.WidgetGriefingEntry;
import net.mobspawntweak.gui.widgets.WidgetListGriefing;

public class GuiMobGriefing extends GuiListBase<GriefingBehavior, WidgetGriefingEntry, WidgetListGriefing>
{
    private String query = "";
    private GuiTextFieldGeneric searchField;

    public GuiMobGriefing()
    {
        super(10, 74);

        this.title = StringUtils.translate("mobspawntweak.gui.title.griefing");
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
        final int y = 26;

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
        tabGriefing.setEnabled(false);
        this.addButton(tabGriefing, (button, mouseButton) -> { });
        x += tabGriefing.getWidth() + 2;

        ButtonGeneric tabFeatures = new ButtonGeneric(x, y, -1, 20,
                StringUtils.translate("mobspawntweak.gui.tab.features"));
        this.addButton(tabFeatures, (button, mouseButton) -> GuiBase.openGui(new GuiFeatures().setParent(this.getParent())));

        final int searchY = 48;

        this.addLabel(10, searchY + 6, -1, 10, 0xFFFFFFFF,
                StringUtils.translate("mobspawntweak.gui.label.search"));

        this.searchField = new GuiTextFieldGeneric(70, searchY, 220, 20, this.font);
        this.searchField.setMaxLengthWrapper(64);
        this.searchField.setValueWrapper(this.query);
        this.searchField.setPlaceholder(Text.literal(
                StringUtils.translate("mobspawntweak.gui.hint.search")));
        this.addTextField(this.searchField, (textField) ->
        {
            this.query = textField.getValueWrapper();

            if (this.getListWidget() != null)
            {
                this.getListWidget().refreshEntries();
            }

            return true;
        });

        this.setListPosition(10, searchY + 26);
        this.reCreateListWidget();
    }

    public String getQuery()
    {
        return this.query;
    }

    @Override
    protected WidgetListGriefing createListWidget(int listX, int listY)
    {
        return new WidgetListGriefing(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this);
    }
}
