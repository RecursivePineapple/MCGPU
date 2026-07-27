package mcgpu.core.hwaccel.scheduling;

import java.nio.ByteBuffer;
import java.util.Map;

public interface TerminalTask {

    void execute(Map<String, ByteBuffer> inputs);
}
