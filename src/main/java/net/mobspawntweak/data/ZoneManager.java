package net.mobspawntweak.data;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import fi.dy.masa.malilib.util.JsonUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WorldSavePath;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.config.Configs;

public class ZoneManager
{
    public static final ZoneManager INSTANCE = new ZoneManager();
    public static final String WORLD_FILE_NAME = "mob_spawn_tweak_zones.json";

    public static final String LEGACY_WORLD_FILE_NAME = "mob_spawn_control_zones.json";

    private final List<SpawnZone> zones = new ArrayList<>();
    private final List<SpawnZone> legacyZones = new ArrayList<>();

    private Path loadedFile;

    private MinecraftServer loadedServer;
    private boolean loaded;

    private ZoneManager() { }

    public synchronized List<SpawnZone> getZones()
    {
        return new ArrayList<>(this.zones);
    }

    public synchronized void addZone(SpawnZone zone)
    {
        this.zones.add(zone);
    }

    public synchronized void removeZone(SpawnZone zone)
    {
        this.zones.remove(zone);
    }

    public synchronized void clear()
    {
        this.zones.clear();
        this.loadedFile = null;
        this.loadedServer = null;
        this.loaded = false;
    }

    public boolean isSpawnBlocked(ServerWorld world, double x, double y, double z)
    {
        if (Configs.Generic.PREVENT_ALL.getBooleanValue() == false)
        {
            return false;
        }

        boolean loadedForServer;

        synchronized (this)
        {
            loadedForServer = this.loaded && this.loadedServer == world.getServer();
        }

        if (loadedForServer == false)
        {
            this.ensureLoaded(world);
        }

        final List<SpawnZone> list;
        final String dimension = world.getRegistryKey().getValue().toString();

        synchronized (this)
        {
            if (this.zones.isEmpty())
            {
                return false;
            }

            list = new ArrayList<>(this.zones);
        }

        for (SpawnZone zone : list)
        {
            if (zone.isEnabled() && zone.getDimension().equals(dimension) && zone.contains(x, y, z))
            {
                return true;
            }
        }

        return false;
    }

    public boolean intersectsChunk(ServerWorld world, int minX, int minZ, int size)
    {
        final List<SpawnZone> list;

        synchronized (this)
        {
            if (this.zones.isEmpty())
            {
                return false;
            }

            list = new ArrayList<>(this.zones);
        }

        final double maxX = minX + size;
        final double maxZ = minZ + size;
        final String dimension = world.getRegistryKey().getValue().toString();

        for (SpawnZone zone : list)
        {
            if (zone.isEnabled() == false || zone.getDimension().equals(dimension) == false)
            {
                continue;
            }

            final double cx = zone.getCenter().getX() + 0.5;
            final double cz = zone.getCenter().getZ() + 0.5;
            final double r = zone.getRadius();
            final double nx = Math.max(minX, Math.min(cx, maxX));
            final double nz = Math.max(minZ, Math.min(cz, maxZ));
            final double dx = nx - cx;
            final double dz = nz - cz;

            if (dx * dx + dz * dz <= r * r)
            {
                return true;
            }
        }

        return false;
    }

    public void ensureLoaded(ServerWorld world)
    {
        if (world == null)
        {
            return;
        }

        MinecraftServer server = world.getServer();

        if (server == null)
        {
            return;
        }

        synchronized (this)
        {
            if (this.loaded && this.loadedServer == server)
            {
                return;
            }
        }

        this.loadFromServer(server);
    }

    public void ensureLoaded(MinecraftClient mc)
    {
        IntegratedServer server = mc.getServer();

        if (server == null)
        {
            return;
        }

        synchronized (this)
        {
            if (this.loaded && this.loadedServer == server)
            {
                return;
            }
        }

        this.loadFromServer(server);
    }

    private synchronized void loadFromServer(MinecraftServer server)
    {
        final Path file = getWorldFile(server);

        if (file == null)
        {
            MobSpawnTweakMod.LOGGER.warn("Mob Spawn Tweak: could not resolve the world save path, keeping the current zones");
            return;
        }

        List<SpawnZone> read = new ArrayList<>();
        boolean rewrite = false;
        Path readFile = file;

        if (Files.exists(readFile) == false)
        {
            Path legacyFile = getLegacyWorldFile(server);

            if (legacyFile != null && Files.exists(legacyFile))
            {
                readFile = legacyFile;
                rewrite = true;
            }
        }

        if (Files.exists(readFile))
        {
            JsonElement element = JsonUtils.parseJsonFileAsPath(readFile);

            if (element != null && element.isJsonObject())
            {
                readZones(element.getAsJsonObject(), read);
            }
        }
        else
        {
            synchronized (this)
            {
                if (this.legacyZones.isEmpty() == false)
                {
                    read.addAll(this.legacyZones);
                    this.legacyZones.clear();
                    rewrite = true;
                }
            }
        }

        synchronized (this)
        {
            this.zones.clear();
            this.zones.addAll(read);
            this.loadedFile = file;
            this.loadedServer = server;
            this.loaded = true;
        }

        MobSpawnTweakMod.LOGGER.info("Mob Spawn Tweak: loaded {} spawn zone(s) from {}", read.size(), readFile);

        if (rewrite)
        {
            this.saveToFile(file);
        }
    }

    public void loadForWorld(MinecraftClient mc)
    {
        this.ensureLoaded(mc);
    }

    public void saveToWorld(MinecraftClient mc)
    {
        this.ensureLoaded(mc);

        final Path file;

        synchronized (this)
        {
            if (this.loaded == false || this.loadedFile == null)
            {
                return;
            }

            file = this.loadedFile;
        }

        this.saveToFile(file);
    }

    private void saveToFile(Path file)
    {
        JsonObject root = new JsonObject();

        synchronized (this)
        {
            writeZones(root);
        }

        JsonUtils.writeJsonToFileAsPath(root, file);
    }

    public synchronized void readLegacyFromJson(JsonObject root)
    {
        this.legacyZones.clear();

        if (root.has("Zones") && root.get("Zones").isJsonArray())
        {
            JsonArray arr = root.getAsJsonArray("Zones");

            for (JsonElement el : arr)
            {
                if (el.isJsonObject())
                {
                    this.legacyZones.add(SpawnZone.fromJson(el.getAsJsonObject()));
                }
            }
        }
    }

    public static Path getWorldFile(MinecraftClient mc)
    {
        IntegratedServer server = mc.getServer();

        return server != null ? getWorldFile(server) : null;
    }

    public static Path getLegacyWorldFile(MinecraftServer server)
    {
        if (server == null)
        {
            return null;
        }

        try
        {
            return server.getSavePath(WorldSavePath.ROOT).resolve(LEGACY_WORLD_FILE_NAME);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static Path getWorldFile(MinecraftServer server)
    {
        if (server == null)
        {
            return null;
        }

        try
        {
            return server.getSavePath(WorldSavePath.ROOT).resolve(WORLD_FILE_NAME);
        }
        catch (Exception e)
        {
            MobSpawnTweakMod.LOGGER.warn("Mob Spawn Tweak: failed to resolve the world save path", e);
            return null;
        }
    }

    private static void readZones(JsonObject root, List<SpawnZone> out)
    {
        if (root.has("Zones") && root.get("Zones").isJsonArray())
        {
            for (JsonElement el : root.getAsJsonArray("Zones"))
            {
                if (el.isJsonObject())
                {
                    out.add(SpawnZone.fromJson(el.getAsJsonObject()));
                }
            }
        }
    }

    private void writeZones(JsonObject root)
    {
        JsonArray arr = new JsonArray();

        for (SpawnZone zone : this.zones)
        {
            arr.add(zone.toJson());
        }

        root.add("Zones", arr);
    }
}
