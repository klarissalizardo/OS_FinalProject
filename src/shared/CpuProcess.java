
package shared;

public class CpuProcess {

    public String pid;
    public int arrival;
    public int burst;
    public int priority;

    public int completion;
    public int turnaround;
    public int waiting;
    public int response;

    public CpuProcess(String pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }
}