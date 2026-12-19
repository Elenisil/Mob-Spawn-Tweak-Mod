package net.mobspawntweak.gui.widgets;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ButtonOnOff;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.gui.Click;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.data.SpawnZone;
import net.mobspawntweak.data.ZoneDimensions;
import net.mobspawntweak.data.ZoneManager;
import net.mobspawntweak.gui.GuiZoneEditor;

public class WidgetZoneEntry extends WidgetListEntryBase<SpawnZone>
{
    private final WidgetListZones parent;
    private final SpawnZone zone;
    private final boolean isOdd;
    private final int buttonsStartX;

    public WidgetZoneEntry(int x, int y, int width, int height, boolean isOdd,
                           SpawnZone zone, int listIndex, WidgetListZones parent)
    {
        super(x, y, width, height, zone, listIndex);

        this.zone = zone;
        this.isOdd = isOdd;
        this.parent = parent;
        y += 1;

        int posX = x + width - 2;

        posX -= this.addButton(posX, y, ButtonListener.Type.REMOVE);
        posX -= this.addButton(posX, y, ButtonListener.Type.EDIT);
        posX -= this.createButtonOnOff(posX, y, zone.isEnabled(), ButtonListener.Type.ENABLED);

        this.buttonsStartX = posX;
    }

    protected int addButton(int x, int y, ButtonListener.Type type)
    {
        ButtonGeneric button = new ButtonGeneric(x, y, -1, true, type.getDisplayName());
        this.addButton(button, new ButtonListener(type, this));

        return button.getWidth() + 1;
    }

    private int createButtonOnOff(int xRight, int y, boolean isCurrentlyOn, ButtonListener.Type type)
    {
        ButtonOnOff button = new ButtonOnOff(xRight, y, -1, true, type.getTranslationKey(), isCurrentlyOn);
        this.addButton(button, new ButtonListener(type, this));

        return button.getWidth() + 2;
    }

    @Override
    public boolean canSelectAt(Click click)
    {
        return super.canSelectAt(click) && click.x() < this.buttonsStartX;
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected)
    {
        if (selected || this.isMouseOver(mouseX, mouseY))
        {
            RenderUtils.drawRect(ctx, this.x, this.y, this.width, this.height, 0x70FFFFFF);
        }
        else if (this.isOdd)
        {
            RenderUtils.drawRect(ctx, this.x, this.y, this.width, this.height, 0x20FFFFFF);
        }
        else
        {
            RenderUtils.drawRect(ctx, this.x, this.y, this.width, this.height, 0x50FFFFFF);
        }

        String name = this.zone.getName();
        String info = String.format("(%d, %d, %d)  r=%.1f  [%s]",
                this.zone.getCenter().getX(), this.zone.getCenter().getY(), this.zone.getCenter().getZ(),
                this.zone.getRadius(), ZoneDimensions.getDisplayName(this.zone.getDimension()));

        this.drawString(ctx, this.x + 4, this.y + 7, 0xFFFFFFFF, name);
        this.drawString(ctx, this.x + 4 + this.getStringWidth(name) + 8, this.y + 7, 0xFFC0C0C0, info);

        super.render(ctx, mouseX, mouseY, selected);
    }

    private record ButtonListener(Type type, WidgetZoneEntry widget) implements IButtonActionListener
    {
        @Override
        public void actionPerformedWithButton(ButtonBase button, int mouseButton)
        {
            if (this.type == Type.EDIT)
            {
                GuiBase.openGui(new GuiZoneEditor(this.widget.zone));
            }
            else if (this.type == Type.ENABLED)
            {
                this.widget.zone.toggleEnabled();
                Configs.saveToFile();
                this.widget.parent.refreshEntries();
            }
            else if (this.type == Type.REMOVE)
            {
                ZoneManager.INSTANCE.removeZone(this.widget.zone);
                Configs.saveToFile();
                this.widget.parent.refreshEntries();
            }
        }

        public enum Type
        {
            ENABLED     ("mobspawntweak.gui.button.zone_enabled"),
            EDIT        ("mobspawntweak.gui.button.edit"),
            REMOVE      ("mobspawntweak.gui.button.remove");

            private final String translationKey;

            Type(String translationKey)
            {
                this.translationKey = translationKey;
            }

            public String getTranslationKey()
            {
                return this.translationKey;
            }

            public String getDisplayName(Object... args)
            {
                return StringUtils.translate(this.translationKey, args);
            }
        }
    }
}
