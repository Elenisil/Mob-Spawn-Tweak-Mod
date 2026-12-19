package net.mobspawntweak;

import fi.dy.masa.malilib.event.InitializationHandler;
import net.fabricmc.api.ModInitializer;
import net.mobspawntweak.event.InitHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MobSpawnTweakMod implements ModInitializer
{
    public static final Logger LOGGER = LoggerFactory.getLogger(Reference.MOD_ID);

    @Override
    public void onInitialize()
    {
        InitializationHandler.getInstance().registerInitializationHandler(new InitHandler());
    }
}
