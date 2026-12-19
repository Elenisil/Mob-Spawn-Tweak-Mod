package net.mobspawntweak.data;

import com.google.gson.JsonObject;
import fi.dy.masa.malilib.util.JsonUtils;
import net.minecraft.util.math.BlockPos;

public class SpawnZone
{
    public static final String DEFAULT_DIMENSION = "minecraft:overworld";

    private String name;
    private BlockPos center;
    private double radius;
    private boolean enabled;
    private String dimension = DEFAULT_DIMENSION;

    public SpawnZone(String name, BlockPos center, double radius)
    {
        this.name = name;
        this.center = center;
        this.radius = radius;
        this.enabled = true;
    }

    public String getName()
    {
        return this.name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public BlockPos getCenter()
    {
        return this.center;
    }

    public void setCenter(BlockPos center)
    {
        this.center = center;
    }

    public double getRadius()
    {
        return this.radius;
    }

    public void setRadius(double radius)
    {
        this.radius = radius;
    }

    public String getDimension()
    {
        return this.dimension;
    }

    public void setDimension(String dimension)
    {
        this.dimension = (dimension != null && dimension.isBlank() == false) ? dimension.trim() : DEFAULT_DIMENSION;
    }

    public boolean isEnabled()
    {
        return this.enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public void toggleEnabled()
    {
        this.enabled = ! this.enabled;
    }

    public boolean contains(double x, double y, double z)
    {
        final double cx = this.center.getX() + 0.5;
        final double cy = this.center.getY() + 0.5;
        final double cz = this.center.getZ() + 0.5;
        final double dx = x - cx;
        final double dy = y - cy;
        final double dz = z - cz;

        return dx * dx + dy * dy + dz * dz <= this.radius * this.radius;
    }

    public JsonObject toJson()
    {
        JsonObject obj = new JsonObject();
        obj.addProperty("name", this.name);
        obj.addProperty("x", this.center.getX());
        obj.addProperty("y", this.center.getY());
        obj.addProperty("z", this.center.getZ());
        obj.addProperty("radius", this.radius);
        obj.addProperty("enabled", this.enabled);
        obj.addProperty("dimension", this.dimension);
        return obj;
    }

    public static SpawnZone fromJson(JsonObject obj)
    {
        String name = JsonUtils.getStringOrDefault(obj, "name", "Zone");
        int x = JsonUtils.getIntegerOrDefault(obj, "x", 0);
        int y = JsonUtils.getIntegerOrDefault(obj, "y", 64);
        int z = JsonUtils.getIntegerOrDefault(obj, "z", 0);
        double radius = JsonUtils.getDoubleOrDefault(obj, "radius", 32.0);
        boolean enabled = JsonUtils.getBooleanOrDefault(obj, "enabled", true);

        SpawnZone zone = new SpawnZone(name, new BlockPos(x, y, z), radius);
        zone.setEnabled(enabled);
        zone.setDimension(JsonUtils.getStringOrDefault(obj, "dimension", DEFAULT_DIMENSION));
        return zone;
    }
}
