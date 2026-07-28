package mcgpu.core.hwaccel.scheduling;

import java.util.Map;

import com.github.bsideup.jabel.Desugar;

import mcgpu.core.hwaccel.buffer.GPUBuffer;

@Desugar
public record KernelSubmissionResult(Map<String, GPUBuffer> outputs) {

}
