package shared;

import java.util.ArrayList;
import java.util.List;


public class CpuSimResult {

  
    public static class GanttSegment {
        public String pid;  
        public int start;
        public int end;

        public GanttSegment(String pid, int start, int end) {
            this.pid = pid;
            this.start = start;
            this.end = end;
        }
    }

   
    public List<GanttSegment> segments = new ArrayList<>();

    
    public List<CpuProcess> processes = new ArrayList<>();

   
    public int totalTime;
    public double avgTurnaround;
    public double avgWaiting;
    public double avgResponse;
    public double cpuUtilization;  
    public double throughput;      

    
    public void addSegment(String pid, int start, int end) {
        segments.add(new GanttSegment(pid, start, end));
    }

    
    public void calculate() {
        
        double sumTurnaround = 0;
        double sumWaiting = 0;
        double sumResponse = 0;

        for (CpuProcess p : processes) {
            int first = -1;   
            int last = -1;    

            for (GanttSegment s : segments) {
                if (s.pid.equals(p.pid)) {
                    if (first == -1) {
                        first = s.start;
                    }
                    last = s.end;
                }
            }

            p.completion = last;
            p.turnaround = p.completion - p.arrival;
            p.waiting = p.turnaround - p.burst;
            p.response = first - p.arrival;

            sumTurnaround += p.turnaround;
            sumWaiting += p.waiting;
            sumResponse += p.response;
        }

       
        totalTime = 0;
        int busyTime = 0;
        for (GanttSegment s : segments) {
            totalTime = s.end;
            if (!s.pid.equals("IDLE")) {
                busyTime += s.end - s.start;
            }
        }

        int count = processes.size();
        if (count > 0) {
            avgTurnaround = sumTurnaround / count;
            avgWaiting = sumWaiting / count;
            avgResponse = sumResponse / count;
        }
        if (totalTime > 0) {
            cpuUtilization = busyTime * 100.0 / totalTime;
            throughput = (double) count / totalTime;
        }
    }
}