package mcgpu;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import mcgpu.core.hwaccel.KernelContext;
import mcgpu.generated.Tags;

@Mod(modid = MCGPU.MODID, version = Tags.VERSION, name = "MC GPU", acceptedMinecraftVersions = "[1.7.10]")
public class MCGPU {

    public static final String MODID = "mcgpu";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(MCGPUConfig.class);
        } catch (ConfigException e) {
            throw new RuntimeException(e);
        }

        KernelContext.init();
    }
}
