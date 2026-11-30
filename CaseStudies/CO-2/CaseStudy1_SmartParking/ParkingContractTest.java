
import java.util.*;

public class ParkingContractTest {

    static List<SpotAllocator.ParkingSpot> sampleSpots() {
        return List.of(
            new SpotAllocator.ParkingSpot("P1", SpotAllocator.SpotType.TWO_WHEELER),
            new SpotAllocator.ParkingSpot("P2", SpotAllocator.SpotType.COMPACT),
            new SpotAllocator.ParkingSpot("P3", SpotAllocator.SpotType.ELECTRIC),
            new SpotAllocator.ParkingSpot("P4", SpotAllocator.SpotType.LARGE)
        );
    }

    static void runContract(String name, SpotAllocator allocator) {

        System.out.println("\nTesting " + name);

        SpotAllocator.Vehicle car =
            new SpotAllocator.Vehicle(
                "TS09AB1234",
                SpotAllocator.VehicleType.CAR,
                false
            );

        int before = allocator.availableSpots();

        Optional<SpotAllocator.Allocation> result =
            allocator.allocate(car, 2);

        check(result.isPresent(),
              "Valid request should allocate");

        SpotAllocator.Allocation a = result.orElseThrow();

        check(!a.id().isBlank(),
              "Allocation ID must exist");

        check(allocator.availableSpots() == before - 1,
              "One spot must be occupied");

        check(allocator.release(a.id()),
              "Release must succeed");

        check(allocator.availableSpots() == before,
              "Released spot becomes available");

        boolean rejected = false;

        try {
            allocator.allocate(car, 0);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check(rejected,
              "Zero duration must be rejected");

        System.out.println(name + " PASSED");
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) {

        runContract(
            "FirstFit",
            new FirstFitAllocator(sampleSpots())
        );

        runContract(
            "CompactFirst",
            new CompactFirstAllocator(sampleSpots())
        );

        runContract(
            "AccessiblePriority",
            new AccessiblePriorityAllocator(sampleSpots())
        );

        try {
            runContract(
                "Saboteur",
                new SaboteurAllocator(sampleSpots())
            );

        } catch (AssertionError e) {
            System.out.println(
                "Saboteur detected: " + e.getMessage()
            );
        }
    }
}
