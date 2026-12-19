package net.mobspawntweak.gui.widgets;

import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.StringUtils;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;

public class WidgetGriefingEntry extends WidgetListEntryBase<GriefingBehavior>
{
    private static final int COLOR_LABEL = 0xFFFFFFFF;

    private final GriefingBehavior behavior;
    private final WidgetListGriefing parent;
    private final ButtonGeneric toggleButton;

    public WidgetGriefingEntry(int x, int y, int width, int height, boolean isOdd,
                               GriefingBehavior behavior, int listIndex, WidgetListGriefing parent)
    {
        super(x, y, width, height, behavior, listIndex);

        this.behavior = behavior;
        this.parent = parent;

        this.toggleButton = new ButtonGeneric(x + width - 2, y + 1,
                parent.getToggleButtonWidth(), true, getStatusText(behavior));
        this.addButton(this.toggleButton, new ButtonListener(this));
    }

    private static String getStatusText(GriefingBehavior behavior)
    {
        boolean disabled = MobGriefingControl.INSTANCE.isDisabled(behavior);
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

        this.drawString(ctx, this.x + 4, textY, COLOR_LABEL, disable);
        this.drawString(ctx, this.x + this.parent.getLabelDashX(), textY, COLOR_LABEL, "-");
        this.drawString(ctx, this.x + this.parent.getLabelNameX(), textY, COLOR_LABEL,
                this.behavior.getDisplayName());

        super.render(ctx, mouseX, mouseY, selected);
    }

    private static class ButtonListener implements IButtonActionListener
    {
        private final WidgetGriefingEntry widget;

        private ButtonListener(WidgetGriefingEntry widget)
        {
            this.widget = widget;
        }

        @Override
        public void actionPerformedWithButton(ButtonBase button, int mouseButton)
        {
            MobGriefingControl.INSTANCE.toggle(this.widget.behavior);
            this.widget.toggleButton.setDisplayString(getStatusText(this.widget.behavior));
            Configs.saveToFile();
        }
    }
}
