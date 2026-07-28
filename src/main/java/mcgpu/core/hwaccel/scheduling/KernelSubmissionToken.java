package mcgpu.core.hwaccel.scheduling;

import com.github.bsideup.jabel.Desugar;

import mcgpu.core.hwaccel.executor.KernelExecutor;

@Desugar
public record KernelSubmissionToken(KernelExecutor executor, Object key, int id, int level) {

}
