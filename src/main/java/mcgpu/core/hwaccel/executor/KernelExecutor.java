package mcgpu.core.hwaccel.executor;

import java.io.Closeable;
import java.util.Map;

import org.lwjgl.vulkan.VkCommandBuffer;

import mcgpu.core.hwaccel.scheduling.ComputePlan;
import mcgpu.core.hwaccel.scheduling.KernelSubmission;
import mcgpu.core.hwaccel.scheduling.KernelSubmissionResult;
import mcgpu.core.hwaccel.scheduling.KernelSubmissionToken;
import mcgpu.core.hwaccel.buffer.BufferAllocator;
import mcgpu.core.hwaccel.buffer.BufferDescriptor;
import mcgpu.core.hwaccel.buffer.ConstantBuffer;
import mcgpu.threading.CallingThread;
import mcgpu.threading.ThreadType;
import me.eigenraven.lwjgl3ify.api.Lwjgl3Aware;

@Lwjgl3Aware
public interface KernelExecutor<Key> extends Closeable {

    @CallingThread(ThreadType.WORKER)
    @Override
    void close();

    @CallingThread(ThreadType.WORKER)
    boolean isCompiled();

    @CallingThread(ThreadType.WORKER)
    void compile(ConstantBuffer constants);

    @CallingThread(ThreadType.SERVER)
    Map<String, BufferDescriptor> getOutputs(
        ComputePlan plan, KernelSubmissionToken submission, Key key,
        Map<String, BufferDescriptor> inputs);

    @CallingThread(ThreadType.WORKER)
    KernelSubmissionResult[] submit(VkCommandBuffer commands, BufferAllocator alloc,
        KernelSubmission<Key>[] submissions);
}
