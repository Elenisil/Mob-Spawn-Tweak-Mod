package net.mobspawntweak.event;

import fi.dy.masa.malilib.interfaces.IWorldLoadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.data.ZoneManager;

public class WorldLoadListener implements IWorldLoadListener
{
    @Override
    public void onWorldLoadPre(ClientWorld worldBefore, ClientWorld worldAfter, MinecraftClient mc)
    {
        if (worldBefore != null)
        {
            ZoneManager.INSTANCE.saveToWorld(mc);
        }
    }

    @Override
    public void onWorldLoadPost(ClientWorld worldBefore, ClientWorld worldAfter, MinecraftClient mc)
    {
        if (worldAfter == null)
        {
            ZoneManager.INSTANCE.clear();
            return;
        }

        MobSpawnTweakMod.LOGGER.info("Mob Spawn Tweak: joining a world (server present: {})",
                mc.getServer() != null);

        ZoneManager.INSTANCE.loadForWorld(mc);
    }
}
