package mcgpu.core.hwaccel.scheduling;

import java.util.Map;

import org.jetbrains.annotations.ApiStatus.Internal;

import com.github.bsideup.jabel.Desugar;

import mcgpu.core.hwaccel.buffer.BufferDescriptor;

@Internal
@Desugar
public record KernelJob(KernelSubmissionToken submission, Map<String, BufferDescriptor> inputs,
    Map<String, BufferDescriptor> outputs) {

}
