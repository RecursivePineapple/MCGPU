package mcgpu;

import com.gtnewhorizon.gtnhlib.config.Config;

@Config(modid = MCGPU.MODID)
public class MCGPUConfig {

    @Config.LangKey("mcgpu.config.dump_compute_code")
    @Config.Comment("Dumps compute shader GLSL code.")
    public static boolean dumpComputeShaderCode = false;

}
