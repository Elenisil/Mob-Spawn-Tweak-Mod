package net.mobspawntweak.data;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class MobSpawnControl
{
    public static final MobSpawnControl INSTANCE = new MobSpawnControl();

    private final Set<Identifier> disabled = new HashSet<>();
    private List<EntityType<?>> allMobs;

    private MobSpawnControl() { }

    public boolean isDisabled(EntityType<?> type)
    {
        return this.disabled.contains(Registries.ENTITY_TYPE.getId(type));
    }

    public void setDisabled(EntityType<?> type, boolean disabled)
    {
        Identifier id = Registries.ENTITY_TYPE.getId(type);

        if (disabled)
        {
            this.disabled.add(id);
        }
        else
        {
            this.disabled.remove(id);
        }
    }

    public void toggle(EntityType<?> type)
    {
        this.setDisabled(type, this.isDisabled(type) == false);
    }

    public List<EntityType<?>> getAllMobs()
    {
        if (this.allMobs == null)
        {
            this.allMobs = new ArrayList<>();

            for (EntityType<?> type : Registries.ENTITY_TYPE)
            {
                if (type.getSpawnGroup() == SpawnGroup.MISC)
                {
                    continue;
                }

                String path = Registries.ENTITY_TYPE.getId(type).getPath();

                if (path.equals("breeze") || path.equals("giant") || path.equals("illusioner") ||
                    path.equals("vex") || path.equals("trader_llama") || path.equals("silverfish"))
                {
                    continue;
                }

                this.allMobs.add(type);
            }

            this.allMobs.sort(Comparator.comparing(type -> type.getName().getString(), String.CASE_INSENSITIVE_ORDER));

        }

        return this.allMobs;
    }

    public List<EntityType<?>> getMatchingMobs(String query)
    {
        List<EntityType<?>> all = this.getAllMobs();

        if (query == null || query.isBlank())
        {
            return new ArrayList<>(all);
        }

        final String q = query.trim().toLowerCase(Locale.ROOT);
        List<EntityType<?>> result = new ArrayList<>();

        for (EntityType<?> type : all)
        {
            String name = type.getName().getString().toLowerCase(Locale.ROOT);
            String id = Registries.ENTITY_TYPE.getId(type).getPath().toLowerCase(Locale.ROOT);

            if (name.contains(q) || id.contains(q))
            {
                result.add(type);
            }
        }

        return result;
    }

    public void readFromJson(JsonObject root)
    {
        this.disabled.clear();

        if (root.has("DisabledMobs") && root.get("DisabledMobs").isJsonArray())
        {
            JsonArray arr = root.getAsJsonArray("DisabledMobs");

            for (JsonElement el : arr)
            {
                if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isString())
                {
                    Identifier id = Identifier.tryParse(el.getAsString());

                    if (id != null)
                    {
                        this.disabled.add(id);
                    }
                }
            }
        }
    }

    public void writeToJson(JsonObject root)
    {
        JsonArray arr = new JsonArray();

        for (Identifier id : this.disabled)
        {
            arr.add(id.toString());
        }

        root.add("DisabledMobs", arr);
    }
}
