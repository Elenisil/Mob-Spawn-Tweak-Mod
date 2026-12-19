package net.mobspawntweak.gui.widgets;

import java.util.Collection;

import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.util.StringUtils;
import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;
import net.mobspawntweak.gui.GuiMobGriefing;

public class WidgetListGriefing extends WidgetListBase<GriefingBehavior, WidgetGriefingEntry>
{
    private final GuiMobGriefing parent;
    private final int toggleButtonWidth;
    private final int labelDashX;
    private final int labelNameX;

    public WidgetListGriefing(int x, int y, int width, int height, GuiMobGriefing parent)
    {
        super(x, y, width, height, null);

        this.parent = parent;
        this.browserEntryHeight = 22;

        String disable = StringUtils.translate("mobspawntweak.gui.label.disable");
        String yes = StringUtils.translate("mobspawntweak.gui.label.yes");
        String no = StringUtils.translate("mobspawntweak.gui.label.no");

        this.labelDashX = 4 + this.getStringWidth(disable) + 6;
        this.labelNameX = this.labelDashX + this.getStringWidth("-") + 6;
        this.toggleButtonWidth = (Math.max(this.getStringWidth(yes), this.getStringWidth(no)) + 14) * 5;
    }

    public int getToggleButtonWidth()
    {
        return this.toggleButtonWidth;
    }

    public int getLabelDashX()
    {
        return this.labelDashX;
    }

    public int getLabelNameX()
    {
        return this.labelNameX;
    }

    @Override
    protected Collection<GriefingBehavior> getAllEntries()
    {
        return MobGriefingControl.INSTANCE.getMatching(this.parent.getQuery());
    }

    @Override
    protected WidgetGriefingEntry createListEntryWidget(int x, int y, int listIndex, boolean isOdd, GriefingBehavior entry)
    {
        return new WidgetGriefingEntry(x, y, this.browserEntryWidth, this.browserEntryHeight,
                isOdd, entry, listIndex, this);
    }
}
