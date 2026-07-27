package mcgpu.core.hwaccel.executor;

import java.util.HashMap;
import java.util.Map;

import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkCommandBuffer;

import com.google.common.collect.ImmutableMap;
import mcgpu.core.hwaccel.KernelContext;
import mcgpu.core.hwaccel.buffer.BufferAllocator;
import mcgpu.core.hwaccel.buffer.BufferDescriptor;
import mcgpu.core.hwaccel.buffer.BufferLayout;
import mcgpu.core.hwaccel.buffer.ConstantBuffer;
import mcgpu.core.hwaccel.buffer.GPUBuffer;
import mcgpu.core.hwaccel.scheduling.ComputePlan;
import mcgpu.core.hwaccel.scheduling.KernelSubmission;
import mcgpu.core.hwaccel.scheduling.KernelSubmissionResult;
import mcgpu.core.hwaccel.scheduling.KernelSubmissionToken;
import mcgpu.core.hwaccel.shader.Kernel;
import mcgpu.core.hwaccel.shader.KernelBuilder;
import mcgpu.core.hwaccel.shader.PushConstantLayout;
import me.eigenraven.lwjgl3ify.api.Lwjgl3Aware;

@Lwjgl3Aware
public abstract class StandardKernelExecutor<Key> implements KernelExecutor<Key> {

    private final Map<String, BufferLayout> inputs = new HashMap<>(), outputs = new HashMap<>();

    private Kernel pipeline;
    private PushConstantLayout pushConstants;

    @Override
    public boolean isCompiled() {
        return pipeline != null;
    }

    @Override
    public void compile(ConstantBuffer constants) {
        KernelBuilder builder = new KernelBuilder(constants);

        String code = generateKernel(builder);

        code = code.replace("$preamble", builder.preamble)
            .replace("$pc", builder.pushConstants.getPushConstantDefinition());

        this.pipeline = new Kernel(this.toString(), code);
        this.pushConstants = builder.pushConstants;
        this.inputs.putAll(builder.inputs);
        this.outputs.putAll(builder.outputs);
    }

    protected abstract String generateKernel(KernelBuilder builder);

    @Override
    public void close() {
        pipeline.destroy();
    }

    @Override
    public Map<String, BufferDescriptor> getOutputs(
        ComputePlan plan, KernelSubmissionToken submission, Key key,
        Map<String, BufferDescriptor> inputs) {

        this.inputs.forEach(
            (name, layout) -> {
                inputs.get(name)
                    .assertLayout(layout);
            });

        var outputs = ImmutableMap.<String, BufferDescriptor>builder();

        this.outputs.forEach((name, layout) -> { outputs.put(name, plan.describeBuffer(submission, layout)); });

        return outputs.build();
    }

    @Override
    public KernelSubmissionResult[] submit(VkCommandBuffer commands, BufferAllocator alloc,
        KernelSubmission<Key>[] submissions) {
        pipeline.bind(commands);

        KernelSubmissionResult[] results = new KernelSubmissionResult[submissions.length];

        for (int i = 0; i < submissions.length; i++) {
            var outputs = ImmutableMap.<String, GPUBuffer>builder();

            this.outputs.forEach((name, layout) -> {
                GPUBuffer buffer = alloc.alloc(layout);

                outputs.put(name, buffer);
            });

            var outputMap = outputs.build();

            results[i] = new KernelSubmissionResult(outputMap);

            Map<String, GPUBuffer> buffers = new HashMap<>();
            buffers.putAll(submissions[i].inputs());
            buffers.putAll(outputMap);

            pushConstants.upload(
                commands,
                KernelContext.getScheduler()
                    .getPipelineLayout(),
                buffers,
                getParameters(submissions[i].key()));

            dispatch(commands);
        }

        return results;
    }

    protected Map<String, Number> getParameters(Key key) {
        return ImmutableMap.of();
    }

    protected void dispatch(VkCommandBuffer commands) {
        VK10.vkCmdDispatch(commands, 1, 1, 1);
    }
}
