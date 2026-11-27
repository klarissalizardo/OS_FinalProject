package algorithms;
import java.util.*;
import shared.*;

public class CpuRoundRobin implements CpuAlgorithm {

    @Override
    public CpuSimResult run(List<CpuProcess> processes, int quantum) {
                if (quantum <= 0) {
            throw new IllegalArgumentException("Quantum must be greater than 0");
        }
        return null;
    }
}