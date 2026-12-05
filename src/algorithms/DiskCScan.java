//Owner: Rein Kimberly F. Tan

package algorithms;

import java.util.ArrayList;
import java.util.Collections;   
import java.util.List;
import shared.*;

public class DiskCScan implements DiskAlgorithm {

    @Override
    public DiskSimResult run(List<Integer> requests, int head, int diskSize, HeadDirection direction) {
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be greater than 0");
        }
        int last = diskSize - 1;

        if (head < 0 || head > last) {
            throw new IllegalArgumentException("Head must be between 0 and " + last);
        }
        for (int r : requests) {
            if (r < 0 || r > last) {
                throw new IllegalArgumentException("Request " + r + " is outside 0.." + last);
            }
        }

        List<Integer> sorted = new ArrayList<>(requests);
        Collections.sort(sorted);

        List<Integer> lowerPart = new ArrayList<>(); 
        List<Integer> upperPart = new ArrayList<>();  
        for (int r : sorted) {
            if (r >= head) upperPart.add(r);
            else lowerPart.add(r);
        }

        DiskSimResult result = new DiskSimResult();
        result.begin(head, diskSize);
        int current = head;

        if (direction == HeadDirection.RIGHT) {
            for (int r : upperPart) {
                result.serve(r);
                current = r;
            }
            if (current != last) {
                result.moveTo(last);
            }
            result.moveTo(0);
            current = 0;

            for (int r : lowerPart) {
                result.serve(r);
            }

        } else {

            List<Integer> leftSide = new ArrayList<>(lowerPart);
            List<Integer> rightSide = new ArrayList<>();
            for (int r : upperPart) {
                if (r == head) leftSide.add(r);
                else rightSide.add(r);
            }
            Collections.sort(leftSide, Collections.reverseOrder());
            Collections.sort(rightSide, Collections.reverseOrder());

            for (int r : leftSide) {
                result.serve(r);
                current = r;
            }

            if (current != 0) {
                result.moveTo(0);
            }
     
            result.moveTo(last);
            current = last;
       
            for (int r : rightSide) {
                result.serve(r);
            }
        }

        result.calculate();
        return result;
    }
}