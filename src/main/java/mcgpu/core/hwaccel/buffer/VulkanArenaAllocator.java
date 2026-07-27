package mcgpu.core.hwaccel.buffer;

import mcgpu.utils.MathUtils;

public class VulkanArenaAllocator implements BufferAllocator {

    private int nextByteOffset = 0;

    @Override
    public GPUBuffer alloc(BufferDataType dataType, int lenX, int lenY, int lenZ) {
        int byteLen = dataType.width() * lenX * lenY * lenZ;
        int offset = nextByteOffset;
        nextByteOffset = MathUtils.alignTo(nextByteOffset + byteLen, 16);
        return new VulkanArenaSlot(GPUBufferBinding.Arena, dataType, offset, lenX, lenY, lenZ);
    }

    /** Resets the allocation cursor to zero. Call once at the start of each batch. */
    public void reset() {
        nextByteOffset = 0;
    }

    /** Returns the current high-water mark in bytes (useful for {@code ensureArenaCapacity}). */
    public int currentByteLen() {
        return nextByteOffset;
    }
}
