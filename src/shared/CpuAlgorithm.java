package shared;
import java.util.List;

public interface CpuAlgorithm {
    CpuSimResult run(List<CpuProcess> processes, int quantum);
}