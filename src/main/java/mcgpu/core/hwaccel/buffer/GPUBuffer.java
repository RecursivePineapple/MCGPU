package mcgpu.core.hwaccel.buffer;

public interface GPUBuffer {

    GPUBufferBinding getBinding();

    BufferDataType getDataType();

    int getBufferOffset();

    default int getBufferLength() {
        return getDataType().width() * getLenX() * getLenY() * getLenZ();
    }

    int getLenX();

    int getLenY();

    int getLenZ();
}
