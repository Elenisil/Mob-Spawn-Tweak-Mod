package net.mobspawntweak.data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class MobGriefingControl
{
    public static final MobGriefingControl INSTANCE = new MobGriefingControl();

    private final Set<String> disabled = new HashSet<>();

    private MobGriefingControl() { }

    public boolean isDisabled(GriefingBehavior behavior)
    {
        return this.disabled.contains(behavior.getId());
    }

    public void toggle(GriefingBehavior behavior)
    {
        if (this.isDisabled(behavior))
        {
            this.disabled.remove(behavior.getId());
        }
        else
        {
            this.disabled.add(behavior.getId());
        }
    }

    public List<GriefingBehavior> getMatching(String query)
    {
        List<GriefingBehavior> list = new ArrayList<>();

        for (GriefingBehavior behavior : GriefingBehavior.values())
        {
            if (behavior.matches(query))
            {
                list.add(behavior);
            }
        }

        return list;
    }

    public void readFromJson(JsonObject root)
    {
        this.disabled.clear();

        if (root.has("DisabledGriefing") && root.get("DisabledGriefing").isJsonArray())
        {
            JsonArray arr = root.getAsJsonArray("DisabledGriefing");

            for (JsonElement el : arr)
            {
                if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isString())
                {
                    GriefingBehavior behavior = GriefingBehavior.byId(el.getAsString());

                    if (behavior != null)
                    {
                        this.disabled.add(behavior.getId());
                    }
                }
            }
        }
    }

    public void writeToJson(JsonObject root)
    {
        JsonArray arr = new JsonArray();

        for (GriefingBehavior behavior : GriefingBehavior.values())
        {
            if (this.disabled.contains(behavior.getId()))
            {
                arr.add(behavior.getId());
            }
        }

        root.add("DisabledGriefing", arr);
    }
}
