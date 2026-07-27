package mcgpu.core.hwaccel.scheduling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.ApiStatus.Internal;

import com.google.common.collect.ImmutableMap;

import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import mcgpu.core.hwaccel.buffer.BufferDataType;
import mcgpu.core.hwaccel.buffer.BufferDescriptor;
import mcgpu.core.hwaccel.buffer.BufferLayout;
import mcgpu.core.hwaccel.executor.KernelExecutor;

public class ComputePlan {

    @Internal
    public int nextSubmission, nextBuffer, maxLevel;

    @Internal
    public final Int2ObjectLinkedOpenHashMap<KernelJob> submits = new Int2ObjectLinkedOpenHashMap<>();

    @Internal
    public final List<Terminal> terminals = new ArrayList<>();

    public BufferDescriptor describeBuffer(KernelSubmissionToken submission, BufferDataType dataType, int lenX) {
        return describeBuffer(submission, dataType, lenX, 1, 1);
    }

    public BufferDescriptor describeBuffer(KernelSubmissionToken submission, BufferDataType dataType, int lenX,
        int lenY) {
        return describeBuffer(submission, dataType, lenX, lenY, 1);
    }

    public BufferDescriptor describeBuffer(KernelSubmissionToken submission, BufferDataType dataType, int lenX,
        int lenY, int lenZ) {
        return new BufferDescriptor(submission, nextBuffer++, dataType, lenX, lenY, lenZ);
    }

    public BufferDescriptor describeBuffer(KernelSubmissionToken submission, BufferLayout layout) {
        return describeBuffer(submission, layout.dataType(), layout.lenX(), layout.lenY(), layout.lenZ());
    }

    public <Key> Map<String, BufferDescriptor> submit(KernelExecutor<Key> executor, Key key) {
        return submit(executor, key, ImmutableMap.of());
    }

    public Map<String, BufferDescriptor> submit(KernelExecutor<Void> executor, Map<String, BufferDescriptor> inputs) {
        return submit(executor, null, inputs);
    }

    public <Key> Map<String, BufferDescriptor> submit(KernelExecutor<Key> executor, Key key,
        Map<String, BufferDescriptor> inputs) {
        int id = nextSubmission++;

        int level = inputs.values()
            .stream()
            .mapToInt(
                d -> d.submission()
                    .level())
            .max()
            .orElse(-1) + 1;
        this.maxLevel = Math.max(this.maxLevel, level);

        KernelSubmissionToken submission = new KernelSubmissionToken(executor, key, id, level);

        Map<String, BufferDescriptor> outputs = executor.getOutputs(this, submission, key, inputs);

        submits.put(id, new KernelJob(submission, ImmutableMap.copyOf(inputs), ImmutableMap.copyOf(outputs)));

        return outputs;
    }

    public void terminal(Map<String, BufferDescriptor> inputs, TerminalTask task) {
        this.terminals.add(new Terminal(inputs, task));
    }
}
