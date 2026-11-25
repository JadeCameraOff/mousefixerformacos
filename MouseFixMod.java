package ru.bestlion.mousefix;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = MouseFixMod.MOD_ID, name = "Mouse macOS Fixer (by jade)", version = "0.2.2",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public final class MouseFixMod {
    public static final String MOD_ID = "macmousebuttonfix";
    private static final Logger LOGGER = LogManager.getLogger("MouseMacOSFixer");
    @Mod.EventHandler
    public void onInitialize(FMLInitializationEvent event) {
        if (RawButtonBridge.initialize()) {
            LOGGER.info("Mac raw mouse button bridge active; LWJGL2 side-button ID collapse will be corrected.");
        } else {
            LOGGER.warn("Raw mouse bridge unavailable; distinct side-button IDs cannot be recovered from LWJGL2 events.");
        }
    }

}
