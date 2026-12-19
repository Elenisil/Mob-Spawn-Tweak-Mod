package net.mobspawntweak.event;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.config.Hotkeys;
import net.mobspawntweak.gui.GuiZoneManager;

public class Callbacks
{
    private static final TextColor ORANGE = TextColor.fromRgb(0xFFFFA500);

    private static final Pattern UUID_PATTERN =
            Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
    private static final AtomicInteger LOGGED_COPIES = new AtomicInteger();

    public static void init()
    {
        Hotkeys.OPEN_GUI.getKeybind().setCallback((action, key) ->
        {
            GuiBase.openGui(new GuiZoneManager());
            return true;
        });

        Configs.Generic.RENDER_ZONE.getKeybind().setCallback((action, key) ->
        {
            Configs.Generic.RENDER_ZONE.toggleBooleanValue();
            InfoUtils.printBooleanConfigToggleMessage(Configs.Generic.RENDER_ZONE.getPrettyName(),
                    Configs.Generic.RENDER_ZONE.getBooleanValue());
            Configs.saveToFile();
            return true;
        });

        Configs.Generic.SHOW_MOB_HEALTH.getKeybind().setCallback((action, key) ->
        {
            Configs.Generic.SHOW_MOB_HEALTH.toggleBooleanValue();
            InfoUtils.printBooleanConfigToggleMessage(Configs.Generic.SHOW_MOB_HEALTH.getPrettyName(),
                    Configs.Generic.SHOW_MOB_HEALTH.getBooleanValue());
            Configs.saveToFile();
            return true;
        });

        Configs.Generic.COPY_TARGET_UUID.getKeybind().setCallback((action, key) ->
        {
            if (Configs.Generic.COPY_TARGET_UUID.getBooleanValue() == false)
            {
                return true;
            }

            MinecraftClient mc = MinecraftClient.getInstance();

            if (mc.player == null || mc.currentScreen != null)
            {
                return true;
            }

            HitResult hit = mc.crosshairTarget;
            Entity target = hit != null && hit.getType() == HitResult.Type.ENTITY && hit instanceof EntityHitResult entityHit ?
                    entityHit.getEntity() : null;

            if (target instanceof LivingEntity == false)
            {
                InfoUtils.printActionbarMessage("mobspawntweak.message.no_target");
                return true;
            }

            UUID uuidObject = target.getUuid();
            String uuid = uuidObject != null ? uuidObject.toString() : "";

            if (UUID_PATTERN.matcher(uuid).matches() == false)
            {
                MobSpawnTweakMod.LOGGER.warn("Mob Spawn Tweak: refusing to copy an invalid uuid [{}]", uuid);
                return true;
            }

            mc.keyboard.setClipboard(uuid);

            if (LOGGED_COPIES.getAndIncrement() < 5)
            {
                MobSpawnTweakMod.LOGGER.info("Mob Spawn Tweak: copied uuid [{}] (length {})", uuid, uuid.length());
            }

            mc.inGameHud.getChatHud().addMessage(Text.literal(
                    StringUtils.translate("mobspawntweak.message.uuid_copied"))
                    .setStyle(Style.EMPTY.withColor(ORANGE)));
            return true;
        });
    }
}
