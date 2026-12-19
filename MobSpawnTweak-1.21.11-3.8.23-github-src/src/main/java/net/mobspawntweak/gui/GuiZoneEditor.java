package net.mobspawntweak.gui;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiTextFieldDouble;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.GuiTextFieldInteger;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.data.SpawnZone;
import net.mobspawntweak.data.ZoneDimensions;

public class GuiZoneEditor extends GuiBase
{
    private final SpawnZone zone;

    private String dimension;
    private ButtonGeneric dimensionButton;

    private GuiTextFieldGeneric nameField;
    private GuiTextFieldInteger xField;
    private GuiTextFieldInteger yField;
    private GuiTextFieldInteger zField;
    private GuiTextFieldDouble radiusField;

    public GuiZoneEditor(SpawnZone zone)
    {
        this.zone = zone;
        this.dimension = zone.getDimension();
        this.title = StringUtils.translate("mobspawntweak.gui.title.zone_editor", zone.getName());
    }

    @Override
    public void initGui()
    {
        super.initGui();

        final int x = 10;
        final int labelW = 90;
        final int fieldW = 170;
        final int rowH = 26;
        int y = 40;

        this.addLabel(x, y + 5, labelW, 12, 0xFFFFFFFF, StringUtils.translate("mobspawntweak.gui.label.name"));
        this.nameField = new GuiTextFieldGeneric(x + labelW, y, fieldW, 18, this.font);
        this.nameField.setMaxLengthWrapper(64);
        this.nameField.setValueWrapper(this.zone.getName());
        this.addTextField(this.nameField, (textField) -> { this.clearStaleSelections(); return true; });
        y += rowH;

        this.xField = this.addIntField(x, y, labelW, fieldW, this.zone.getCenter().getX(), "mobspawntweak.gui.label.x");
        y += rowH;
        this.yField = this.addIntField(x, y, labelW, fieldW, this.zone.getCenter().getY(), "mobspawntweak.gui.label.y");
        y += rowH;
        this.zField = this.addIntField(x, y, labelW, fieldW, this.zone.getCenter().getZ(), "mobspawntweak.gui.label.z");
        y += rowH;

        this.addLabel(x, y + 5, labelW, 12, 0xFFFFFFFF, StringUtils.translate("mobspawntweak.gui.label.dimension"));
        this.dimensionButton = new ButtonGeneric(x + labelW, y, fieldW, 18,
                ZoneDimensions.getDisplayName(this.dimension));
        this.addButton(this.dimensionButton, (button, mouseButton) ->
        {
            this.clearAllSelections();
            this.cycleDimension();
        });
        y += rowH;

        this.addLabel(x, y + 5, labelW, 12, 0xFFFFFFFF, StringUtils.translate("mobspawntweak.gui.label.radius"));
        this.radiusField = new GuiTextFieldDouble(x + labelW, y, fieldW, 18, this.font);
        this.radiusField.setValueWrapper(String.format("%.1f", this.zone.getRadius()));
        this.addTextField(this.radiusField, (textField) -> { this.clearStaleSelections(); return true; });
        y += rowH;

        ButtonGeneric centerButton = new ButtonGeneric(x, y + 4, -1, 20,
                StringUtils.translate("mobspawntweak.gui.button.center_here"));
        this.addButton(centerButton, (button, mouseButton) ->
        {
            this.clearAllSelections();
            this.setCenterToPlayer();
        });
        y += 28;

        ButtonGeneric saveButton = new ButtonGeneric(x, y + 4, -1, 20,
                StringUtils.translate("mobspawntweak.gui.button.save"));
        this.addButton(saveButton, (button, mouseButton) ->
        {
            this.clearAllSelections();
            this.save();
        });

        ButtonGeneric cancelButton = new ButtonGeneric(x, y + 4, -1, 20,
                StringUtils.translate("mobspawntweak.gui.button.cancel"));
        cancelButton.setX(saveButton.getX() + saveButton.getWidth() + 4);
        this.addButton(cancelButton, (button, mouseButton) ->
        {
            this.clearAllSelections();
            GuiBase.openGui(new GuiZoneManager().setParent(this.getParent()));
        });

        this.clearStaleSelections();
    }

    private GuiTextFieldInteger addIntField(int x, int y, int labelW, int fieldW, int value, String labelKey)
    {
        this.addLabel(x, y + 5, labelW, 12, 0xFFFFFFFF, StringUtils.translate(labelKey));

        GuiTextFieldInteger field = new GuiTextFieldInteger(x + labelW, y, fieldW, 18, this.font);
        field.setMaxLengthWrapper(12);
        field.setValueWrapper(String.valueOf(value));
        this.addTextField(field, (textField) -> { this.clearStaleSelections(); return true; });
        return field;
    }

    private void clearStaleSelections()
    {
        GuiTextFieldGeneric[] fields = { this.nameField, this.xField, this.yField, this.zField, this.radiusField };

        for (GuiTextFieldGeneric field : fields)
        {
            if (field != null && field.isFocused() == false)
            {
                final int cursor = field.getCursor();
                field.setSelectionStart(cursor);
                field.setSelectionEnd(cursor);
            }
        }
    }

    private void clearAllSelections()
    {
        GuiTextFieldGeneric[] fields = { this.nameField, this.xField, this.yField, this.zField, this.radiusField };

        for (GuiTextFieldGeneric field : fields)
        {
            if (field == null)
            {
                continue;
            }

            field.setFocused(false);
            final int cursor = field.getCursor();
            field.setSelectionStart(cursor);
            field.setSelectionEnd(cursor);
        }
    }

    private void cycleDimension()
    {
        this.dimension = ZoneDimensions.next(this.dimension);
        this.dimensionButton.setDisplayString(ZoneDimensions.getDisplayName(this.dimension));
    }

    private void setCenterToPlayer()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null)
        {
            return;
        }

        BlockPos pos = mc.player.getBlockPos();
        this.xField.setValueWrapper(String.valueOf(pos.getX()));
        this.yField.setValueWrapper(String.valueOf(pos.getY()));
        this.zField.setValueWrapper(String.valueOf(pos.getZ()));
    }

    private void save()
    {
        String name = this.nameField.getValueWrapper().trim();
        BlockPos oldPos = this.zone.getCenter();

        if (name.isEmpty())
        {
            name = this.zone.getName();
        }

        int x = parseInt(this.xField.getValueWrapper(), oldPos.getX());
        int y = parseInt(this.yField.getValueWrapper(), oldPos.getY());
        int z = parseInt(this.zField.getValueWrapper(), oldPos.getZ());
        double radius = parseDouble(this.radiusField.getValueWrapper(), this.zone.getRadius());

        radius = Math.max(0.5, Math.min(512.0, radius));

        this.zone.setName(name);
        this.zone.setCenter(new BlockPos(x, y, z));
        this.zone.setRadius(radius);
        this.zone.setDimension(this.dimension);

        Configs.saveToFile();
        GuiBase.openGui(new GuiZoneManager().setParent(this.getParent()));
    }

    private static int parseInt(String value, int fallback)
    {
        try
        {
            return Integer.parseInt(value.trim());
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }

    private static double parseDouble(String value, double fallback)
    {
        try
        {
            return Double.parseDouble(value.trim().replace(',', '.'));
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }
}
