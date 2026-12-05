// Owner: Ma. Klarissa Mae D. Lizardo

package algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import shared.DiskAlgorithm;
import shared.DiskSimResult;
import shared.HeadDirection;

// SCAN disk scheduling (the elevator algorithm).
// The head moves one way to the END of the disk, then turns around.
public class DIskScan implements DiskAlgorithm {

    @Override
    public DiskSimResult run(List<Integer> requests, int head, int diskSize,
                             HeadDirection direction) {

        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be greater than 0");
        }

        int last = diskSize - 1;

        if (head < 0 || head > last) {
            throw new IllegalArgumentException("Head must be between 0 and last");
        }

        for (int r : requests) {
            if (r < 0 || r > last) {
                throw new IllegalArgumentException("Request is outside 0..last");
            }
        }

        List<Integer> sorted = new ArrayList<Integer>(requests);
        Collections.sort(sorted);
        List<Integer> lowerPart = new ArrayList<Integer>();
        List<Integer> upperPart = new ArrayList<Integer>();

        DiskSimResult result = new DiskSimResult();
        result.begin(head, diskSize);
        int current = head;

        if (direction == HeadDirection.RIGHT) {

            // Requests at or above the head are met on the way right
            for (int r : sorted) {
                if (r >= head) {
                    upperPart.add(r);
                } else {
                    lowerPart.add(r);
                }
            }

            for (int r : upperPart) {
                result.serve(r);
                current = r;
            }

            // Go to the right end of the disk (skip if already there)
            if (current != last) {
                result.moveTo(last);
            }

            // Turn around and serve the rest from largest to smallest
            Collections.sort(lowerPart, Collections.reverseOrder());

            for (int r : lowerPart) {
                result.serve(r);
            }

        } else {

            // Requests at or below the head are met on the way left
            for (int r : sorted) {
                if (r <= head) {
                    lowerPart.add(r);
                } else {
                    upperPart.add(r);
                }
            }

            Collections.sort(lowerPart, Collections.reverseOrder());

            for (int r : lowerPart) {
                result.serve(r);
                current = r;
            }

            // Go to the left end of the disk (skip if already there)
            if (current != 0) {
                result.moveTo(0);
            }

            // Turn around and serve the rest from smallest to largest
            for (int r : upperPart) {
                result.serve(r);
            }
        }

        result.calculate();
        return result;
    }
}