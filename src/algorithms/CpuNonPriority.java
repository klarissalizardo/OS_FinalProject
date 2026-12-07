// Owner: Ma. Klarissa Mae D. Lizardo

package algorithms;

import java.util.ArrayList;
import java.util.List;

import shared.CpuAlgorithm;
import shared.CpuProcess;
import shared.CpuSimResult;


public class CpuNonPriority implements CpuAlgorithm {

    @Override
    public CpuSimResult run(List<CpuProcess> processes, int quantum) {
        
        CpuSimResult result = new CpuSimResult();
        result.processes = processes;

        
        List<CpuProcess> waiting = new ArrayList<CpuProcess>(processes);
        int time = 0;

        while (!waiting.isEmpty()) {

           
            List<CpuProcess> ready = new ArrayList<CpuProcess>();
            for (CpuProcess p : waiting) {
                if (p.arrival <= time) {
                    ready.add(p);
                }
            }

            
            if (ready.isEmpty()) {
                int nextArrival = waiting.get(0).arrival;
                for (CpuProcess p : waiting) {
                    if (p.arrival < nextArrival) {
                        nextArrival = p.arrival;
                    }
                }
                result.addSegment("IDLE", time, nextArrival);
                time = nextArrival;
                continue;
            }

           
            CpuProcess chosen = ready.get(0);
            for (CpuProcess p : ready) {
                if (p.priority < chosen.priority) {
                    chosen = p;
                } else if (p.priority == chosen.priority) {
                    if (p.arrival < chosen.arrival) {
                        chosen = p;
                    } else if (p.arrival == chosen.arrival
                            && p.pid.compareTo(chosen.pid) < 0) {
                        chosen = p;
                    }
                }
            }

            
            result.addSegment(chosen.pid, time, time + chosen.burst);
            time = time + chosen.burst;
            waiting.remove(chosen);
        }

        result.calculate();
        return result;
    }
}