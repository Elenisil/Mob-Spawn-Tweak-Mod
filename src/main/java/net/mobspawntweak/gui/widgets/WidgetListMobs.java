package net.mobspawntweak.gui.widgets;

import java.util.Collection;

import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.entity.EntityType;
import net.mobspawntweak.data.MobSpawnControl;
import net.mobspawntweak.gui.GuiMobSpawning;

public class WidgetListMobs extends WidgetListBase<EntityType<?>, WidgetMobEntry>
{
    private final GuiMobSpawning parent;
    private final int toggleButtonWidth;
    private final int labelDashX;
    private final int labelNameX;

    public WidgetListMobs(int x, int y, int width, int height, GuiMobSpawning parent)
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
    protected Collection<EntityType<?>> getAllEntries()
    {
        return MobSpawnControl.INSTANCE.getMatchingMobs(this.parent.getQuery());
    }

    @Override
    protected WidgetMobEntry createListEntryWidget(int x, int y, int listIndex, boolean isOdd, EntityType<?> entry)
    {
        return new WidgetMobEntry(x, y, this.browserEntryWidth, this.browserEntryHeight,
                isOdd, entry, listIndex, this);
    }
}
