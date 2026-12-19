package net.mobspawntweak.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigBooleanHotkeyed;
import fi.dy.masa.malilib.config.options.ConfigColor;
import fi.dy.masa.malilib.config.options.ConfigInteger;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.JsonUtils;
import net.mobspawntweak.Reference;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.data.MobGriefingControl;
import net.mobspawntweak.data.MobSpawnControl;
import net.mobspawntweak.data.ZoneManager;

public class Configs implements IConfigHandler
{
    public static final Configs INSTANCE = new Configs();
    public static final String CONFIG_FILE = Reference.MOD_ID + ".json";

    private static final String[] LEGACY_CONFIG_FILES = { "mob_spawn_control.json", "spawnzone.json" };

    private static final String GENERIC_KEY = "mobspawntweak.config.generic";

    public static class Generic
    {
        public static final ConfigBoolean          PREVENT_ALL  = new ConfigBoolean         ("preventAllZones", true)
                .apply(GENERIC_KEY);

        public static final ConfigBooleanHotkeyed  RENDER_ZONE  = new ConfigBooleanHotkeyed ("renderZones", false, "")
                .apply(GENERIC_KEY);
        public static final ConfigColor            RENDER_COLOR = new ConfigColor           ("renderColor", "#90EE90")
                .apply(GENERIC_KEY);

        public static final ConfigBooleanHotkeyed  SHOW_MOB_HEALTH = new ConfigBooleanHotkeyed("showMobHealth", false, "")
                .apply(GENERIC_KEY);

        public static final ConfigBooleanHotkeyed  COPY_TARGET_UUID = new ConfigBooleanHotkeyed("copyTargetUuid", true, "")
                .apply(GENERIC_KEY);

        public static final ConfigInteger          RENDER_OPACITY = new ConfigInteger       ("renderOpacity", 25, 0, 100, true)
                .apply(GENERIC_KEY);

        public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
                PREVENT_ALL,
                RENDER_ZONE,
                SHOW_MOB_HEALTH,
                COPY_TARGET_UUID,
                RENDER_COLOR,
                RENDER_OPACITY
        );
    }

    public static void loadIfExists()
    {
        INSTANCE.load();
    }

    public static void saveToFile()
    {
        INSTANCE.save();
    }

    @Override
    public void onConfigsChanged()
    {
        this.save();
    }

    @Override
    public void load()
    {
        Path dir = FileUtils.getConfigDirectory();
        Path file = dir.resolve(CONFIG_FILE);
        boolean migrated = false;

        for (String legacyName : LEGACY_CONFIG_FILES)
        {
            if (Files.exists(file))
            {
                break;
            }

            Path legacy = dir.resolve(legacyName);

            if (Files.exists(legacy))
            {
                MobSpawnTweakMod.LOGGER.info("Mob Spawn Tweak: migrating the config from {}", legacy.getFileName());
                file = legacy;
                migrated = true;
            }
        }

        if (Files.exists(file) && Files.isReadable(file))
        {
            JsonElement element = JsonUtils.parseJsonFileAsPath(file);

            if (element != null && element.isJsonObject())
            {
                JsonObject root = element.getAsJsonObject();
                ConfigUtils.readConfigBase(root, "Generic", Generic.OPTIONS);
                ConfigUtils.readConfigBase(root, "Hotkeys", Hotkeys.HOTKEY_LIST);
                ZoneManager.INSTANCE.readLegacyFromJson(root);
                MobSpawnControl.INSTANCE.readFromJson(root);
                MobGriefingControl.INSTANCE.readFromJson(root);

                if (migrated)
                {
                    this.save();
                }

                return;
            }
        }

        MobSpawnTweakMod.LOGGER.info("No config file found at {}, using defaults.", file.toAbsolutePath());
        ZoneManager.INSTANCE.readLegacyFromJson(new JsonObject());
        MobSpawnControl.INSTANCE.readFromJson(new JsonObject());
        MobGriefingControl.INSTANCE.readFromJson(new JsonObject());
    }

    @Override
    public void save()
    {
        Path dir = FileUtils.getConfigDirectory();

        if (!Files.exists(dir))
        {
            FileUtils.createDirectoriesIfMissing(dir);
        }

        if (!Files.isDirectory(dir))
        {
            MobSpawnTweakMod.LOGGER.error("Failed to save config: directory '{}' does not exist!", dir.toAbsolutePath());
            return;
        }

        JsonObject root = new JsonObject();
        ConfigUtils.writeConfigBase(root, "Generic", Generic.OPTIONS);
        ConfigUtils.writeConfigBase(root, "Hotkeys", Hotkeys.HOTKEY_LIST);
        MobSpawnControl.INSTANCE.writeToJson(root);
        MobGriefingControl.INSTANCE.writeToJson(root);
        JsonUtils.writeJsonToFileAsPath(root, dir.resolve(CONFIG_FILE));

        ZoneManager.INSTANCE.saveToWorld(net.minecraft.client.MinecraftClient.getInstance());
    }

    public static List<IConfigBase> getAllOptions()
    {
        return Generic.OPTIONS;
    }
}
