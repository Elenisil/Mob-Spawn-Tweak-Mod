package net.mobspawntweak.gui.widgets;

import java.util.Collection;

import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import net.mobspawntweak.data.SpawnZone;
import net.mobspawntweak.data.ZoneManager;

public class WidgetListZones extends WidgetListBase<SpawnZone, WidgetZoneEntry>
{
    public WidgetListZones(int x, int y, int width, int height, float zLevel,
                           ISelectionListener<SpawnZone> selectionListener)
    {
        super(x, y, width, height, selectionListener);

        this.browserEntryHeight = 22;
    }

    @Override
    protected Collection<SpawnZone> getAllEntries()
    {
        return ZoneManager.INSTANCE.getZones();
    }

    @Override
    protected WidgetZoneEntry createListEntryWidget(int x, int y, int listIndex, boolean isOdd, SpawnZone entry)
    {
        return new WidgetZoneEntry(x, y, this.browserEntryWidth, this.browserEntryHeight,
                isOdd, entry, listIndex, this);
    }
}
