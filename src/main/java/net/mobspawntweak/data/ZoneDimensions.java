package net.mobspawntweak.data;

import fi.dy.masa.malilib.util.StringUtils;

public final class ZoneDimensions
{
    public static final String OVERWORLD = "minecraft:overworld";
    public static final String NETHER = "minecraft:the_nether";
    public static final String END = "minecraft:the_end";

    private static final String[] IDS = { OVERWORLD, NETHER, END };

    private static final String KEY_PREFIX = "mobspawntweak.gui.dimension.";

    private ZoneDimensions() { }

    public static boolean isValid(String id)
    {
        if (id == null)
        {
            return false;
        }

        for (String candidate : IDS)
        {
            if (candidate.equals(id))
            {
                return true;
            }
        }

        return false;
    }

    public static String next(String id)
    {
        for (int i = 0; i < IDS.length; i++)
        {
            if (IDS[i].equals(id))
            {
                return IDS[(i + 1) % IDS.length];
            }
        }

        return OVERWORLD;
    }

    public static String getDisplayName(String id)
    {
        if (isValid(id))
        {
            return StringUtils.translate(KEY_PREFIX + getShortName(id));
        }

        return id != null ? id : OVERWORLD;
    }

    private static String getShortName(String id)
    {
        if (NETHER.equals(id))
        {
            return "nether";
        }

        if (END.equals(id))
        {
            return "end";
        }

        return "overworld";
    }
}
