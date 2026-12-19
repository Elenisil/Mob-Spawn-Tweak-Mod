package net.mobspawntweak.gui.widgets;

import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.entity.EntityType;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.data.MobSpawnControl;

public class WidgetMobEntry extends WidgetListEntryBase<EntityType<?>>
{
    private static final int COLOR_LABEL = 0xFFFFFFFF;
    private static final int COLOR_GRAY = 0xFFA0A0A0;

    private final EntityType<?> mobType;
    private final WidgetListMobs parent;
    private final ButtonGeneric toggleButton;

    public WidgetMobEntry(int x, int y, int width, int height, boolean isOdd,
                          EntityType<?> type, int listIndex, WidgetListMobs parent)
    {
        super(x, y, width, height, type, listIndex);

        this.mobType = type;
        this.parent = parent;

        this.toggleButton = new ButtonGeneric(x + width - 2, y + 1,
                parent.getToggleButtonWidth(), true, getStatusText(type));
        this.addButton(this.toggleButton, new ButtonListener(this));
    }

    private static String getStatusText(EntityType<?> type)
    {
        boolean disabled = MobSpawnControl.INSTANCE.isDisabled(type);
        String color = disabled ? "§a" : "§c";

        return color + StringUtils.translate(disabled
                ? "mobspawntweak.gui.label.yes"
                : "mobspawntweak.gui.label.no");
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected)
    {
        final int textY = this.y + 7;
        String disable = StringUtils.translate("mobspawntweak.gui.label.disable");
        String suffix = StringUtils.translate("mobspawntweak.gui.label.spawn_suffix");
        String name = this.mobType.getName().getString();

        this.drawString(ctx, this.x + 4, textY, COLOR_LABEL, disable);
        this.drawString(ctx, this.x + this.parent.getLabelDashX(), textY, COLOR_LABEL, "-");
        this.drawString(ctx, this.x + this.parent.getLabelNameX(), textY, COLOR_LABEL, name);
        this.drawString(ctx, this.x + this.parent.getLabelNameX() + this.getStringWidth(name),
                textY, COLOR_LABEL, suffix);

        super.render(ctx, mouseX, mouseY, selected);
    }

    private static class ButtonListener implements IButtonActionListener
    {
        private final WidgetMobEntry widget;

        private ButtonListener(WidgetMobEntry widget)
        {
            this.widget = widget;
        }

        @Override
        public void actionPerformedWithButton(ButtonBase button, int mouseButton)
        {
            MobSpawnControl.INSTANCE.toggle(this.widget.mobType);
            this.widget.toggleButton.setDisplayString(getStatusText(this.widget.mobType));
            Configs.saveToFile();
        }
    }
}
