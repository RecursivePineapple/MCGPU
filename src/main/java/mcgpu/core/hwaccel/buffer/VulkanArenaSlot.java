package mcgpu.core.hwaccel.buffer;

/**
 * An arena slot in the Vulkan device-local arena buffer.
 *
 * <p>
 * Carries the byte offset into the arena buffer and the logical dimensions of the
 * allocation. The actual memory is owned by {@code KernelContext.arenaBuffer} — closing
 * this slot is a no-op.
 */
public final class VulkanArenaSlot implements GPUBuffer {

    @lombok.Getter
    private final GPUBufferBinding binding;
    @lombok.Getter
    private final BufferDataType dataType;
    @lombok.Getter
    private final int bufferOffset;
    @lombok.Getter
    private final int lenX;
    @lombok.Getter
    private final int lenY;
    @lombok.Getter
    private final int lenZ;

    VulkanArenaSlot(GPUBufferBinding binding, BufferDataType dataType, int bufferOffset, int lenX, int lenY, int lenZ) {
        this.binding = binding;
        this.dataType = dataType;
        this.bufferOffset = bufferOffset;
        this.lenX = lenX;
        this.lenY = lenY;
        this.lenZ = lenZ;
    }
}
