import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MapConcurrencyTest {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== 1. Testing HashMap Data Loss (Race Condition) ===");
        testLostUpdates(new HashMap<>());

        System.out.println("\n=== 2. Testing ConcurrentHashMap (Thread-Safe) ===");
        testLostUpdates(new ConcurrentHashMap<>());

        System.out.println("\n=== 3. Testing Fail-Fast vs Fail-Safe Iterators ===");
        testIterationBehavior();
    }

    // Test 1 & 2: Two threads concurrently insert 1,000 entries each (Expected total: 2,000)
    private static void testLostUpdates(Map<String, Integer> map) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Runnable task1 = () -> {
            for (int i = 0; i < 1000; i++) {
                map.put("T1-" + i, i);
            }
        };

        Runnable task2 = () -> {
            for (int i = 0; i < 1000; i++) {
                map.put("T2-" + i, i);
            }
        };

        executor.submit(task1);
        executor.submit(task2);

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println(map.getClass().getSimpleName() + " | Expected Size: 2000 | Actual Size: " + map.size());
    }

    // Test 3: Structural modification during iteration
    private static void testIterationBehavior() {
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("A", "1");
        hashMap.put("B", "2");

        // HashMap throws ConcurrentModificationException (Fail-Fast)
        try {
            Iterator<String> it = hashMap.keySet().iterator();
            while (it.hasNext()) {
                String key = it.next();
                if (key.equals("A")) {
                    hashMap.put("C", "3");
                }
            }
        } catch (Exception e) {
            System.out.println("HashMap Exception Caught: " + e);
        }

        // ConcurrentHashMap handles concurrent modification safely (Weakly Consistent / Fail-Safe)
        Map<String, String> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put("A", "1");
        concurrentMap.put("B", "2");

        Iterator<String> safeIt = concurrentMap.keySet().iterator();
        while (safeIt.hasNext()) {
            String key = safeIt.next();
            if (key.equals("A")) {
                concurrentMap.put("C", "3");
            }
        }
        System.out.println("ConcurrentHashMap Final State: " + concurrentMap);
    }
}
