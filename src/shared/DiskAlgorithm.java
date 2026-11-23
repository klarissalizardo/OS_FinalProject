package shared;

import java.util.List;

public interface DiskAlgorithm {
    DiskSimResult run(List<Integer> requests, int head, int diskSize, HeadDirection direction);
}