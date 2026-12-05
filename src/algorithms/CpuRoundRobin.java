//Owner: Rein Kimberly F. Tan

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
        
        Queue<CpuProcess> ready = new ArrayDeque<>();
        int next = 0;
        int time = 0;

        while (next < sorted.size() || !ready.isEmpty()) {

            if (ready.isEmpty()) {
                CpuProcess p = sorted.get(next++);
                if (p.arrival > time) {
                    result.addSegment("IDLE", time, p.arrival);
                    time = p.arrival;
                }
                ready.add(p);
            }

            CpuProcess current = ready.poll();
            int slice = Math.min(quantum, remaining.get(current));
            result.addSegment(current.pid, time, time + slice);
            time += slice;
            remaining.put(current, remaining.get(current) - slice);

            while (next < sorted.size() && sorted.get(next).arrival <= time) {
                ready.add(sorted.get(next++));
            }
            if (remaining.get(current) > 0) {
                ready.add(current);
            }
        }
        result.calculate();
        return result;
    }
}