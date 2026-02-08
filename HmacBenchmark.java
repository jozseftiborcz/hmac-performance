import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * HMAC performance benchmark: sign messages of various sizes and report average timing.
 * Runs 100 iterations per message size and reports mean time and throughput.
 */
public class HmacBenchmark {

    private static final long[] SIZES = {
        10L * 1024,           // 10 KB
        100L * 1024,          // 100 KB
        1024L * 1024,         // 1 MB
        10L * 1024 * 1024,    // 10 MB
        40L * 1024 * 1024     // 40 MB
    };
    private static final int ITERATIONS = 100;

    public static void main(String[] args) throws Exception {
        System.out.println("HMAC-SHA256 performance benchmark");
        System.out.println("Messages per size: " + ITERATIONS);
        System.out.println("------------------------------------------------------------");

        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));

        for (long size : SIZES) {
            byte[] message = new byte[(int) size];
            new SecureRandom().nextBytes(message);

            double[] timesMs = new double[ITERATIONS];
            for (int i = 0; i < ITERATIONS; i++) {
                long start = System.nanoTime();
                mac.update(message);
                byte[] digest = mac.doFinal();
                timesMs[i] = (System.nanoTime() - start) / 1_000_000.0;
            }

            double avgMs = mean(timesMs);
            double stdMs = stdev(timesMs);
            String sizeLabel = size >= 1024 * 1024
                ? String.format("%.2f MB", size / (1024.0 * 1024.0))
                : String.format("%.1f KB", size / 1024.0);
            double throughputMbps = avgMs > 0
                ? (size / (1024.0 * 1024.0)) / (avgMs / 1000.0)
                : 0;

            System.out.printf("  %10s  avg: %8.3f ms  ± %.3f ms    ~%.2f MB/s%n",
                sizeLabel, avgMs, stdMs, throughputMbps);
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("Done.");
    }

    private static double mean(double[] values) {
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.length;
    }

    private static double stdev(double[] values) {
        if (values.length <= 1) return 0;
        double m = mean(values);
        double sumSq = 0;
        for (double v : values) {
            double d = v - m;
            sumSq += d * d;
        }
        return Math.sqrt(sumSq / (values.length - 1));
    }
}
