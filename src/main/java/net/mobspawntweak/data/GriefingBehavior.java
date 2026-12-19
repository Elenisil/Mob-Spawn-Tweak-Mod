package net.mobspawntweak.data;

import java.util.Locale;

import fi.dy.masa.malilib.util.StringUtils;

public enum GriefingBehavior
{
    CREEPER_EXPLOSION("creeper_explosion"),
    ENDERMAN_PICKUP("enderman_pickup"),
    VILLAGER_HARVEST("villager_harvest"),
    DOOR_BREAKING("door_breaking"),
    SHEEP_EAT_GRASS("sheep_eat_grass"),
    RABBIT_EAT_CROPS("rabbit_eat_crops");

    private final String id;

    GriefingBehavior(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return this.id;
    }

    public String getTranslationKey()
    {
        return "mobspawntweak.griefing." + this.id;
    }

    public String getDisplayName()
    {
        return StringUtils.translate(this.getTranslationKey());
    }

    public boolean matches(String query)
    {
        if (query == null || query.isBlank())
        {
            return true;
        }

        final String q = query.trim().toLowerCase(Locale.ROOT);
        return this.getDisplayName().toLowerCase(Locale.ROOT).contains(q)
                || this.id.contains(q);
    }

    public static GriefingBehavior byId(String id)
    {
        for (GriefingBehavior behavior : values())
        {
            if (behavior.id.equals(id))
            {
                return behavior;
            }
        }

        return null;
    }
}
