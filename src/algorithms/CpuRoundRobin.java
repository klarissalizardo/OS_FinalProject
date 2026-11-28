package algorithms;
import java.util.*;
import shared.*;

public class CpuRoundRobin implements CpuAlgorithm {

    @Override
    public CpuSimResult run(List<CpuProcess> processes, int quantum) {
            if (quantum <= 0) {
            throw new IllegalArgumentException("Quantum must be greater than 0");
        }

        CpuSimResult result = new CpuSimResult();
        result.processes.addAll(processes);

        List<CpuProcess> sorted = new ArrayList<>(processes);
        sorted.sort(Comparator.comparingInt(p -> p.arrival));

        Map<CpuProcess, Integer> remaining = new HashMap<>();
        for (CpuProcess p : sorted) {
            remaining.put(p, p.burst);
        }
        
        return result;
    }
}