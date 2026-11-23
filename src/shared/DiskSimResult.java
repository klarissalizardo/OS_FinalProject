package shared;

import java.util.ArrayList;
import java.util.List;

public class DiskSimResult {

   
    public int startHead;
    public int diskSize;

   
    public List<Integer> path = new ArrayList<>();

    
    public List<Integer> stepMovements = new ArrayList<>();

   
    public List<Integer> serviceOrder = new ArrayList<>();

    
    public int totalMovement;
    public double averageSeek;

   
    public void begin(int startHead, int diskSize) {
        this.startHead = startHead;
        this.diskSize = diskSize;
        path.add(startHead);
    }

    
    public void serve(int cylinder) {
        moveTo(cylinder);
        serviceOrder.add(cylinder);
    }

    
    public void moveTo(int cylinder) {
        int last = path.get(path.size() - 1);
        stepMovements.add(Math.abs(cylinder - last));
        path.add(cylinder);
    }

   
    public void calculate() {
        totalMovement = 0;
        for (int m : stepMovements) {
            totalMovement += m;
        }
        if (serviceOrder.size() > 0) {
            averageSeek = (double) totalMovement / serviceOrder.size();
        }
    }
}