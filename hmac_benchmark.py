#!/usr/bin/env python3
"""
HMAC performance benchmark: sign messages of various sizes and report average timing.
Runs 100 iterations per message size and reports mean time and throughput.
"""

import hashlib
import hmac
import os
import time
from statistics import mean, stdev

# Message sizes in bytes
SIZES = [
    10 * 1024,       # 10 KB
    100 * 1024,      # 100 KB
    1024 * 1024,     # 1 MB
    10 * 1024 * 1024,   # 10 MB
    40 * 1024 * 1024,   # 40 MB
]
ITERATIONS = 100


def run_benchmark():
    key = os.urandom(32)
    results = []

    for size in SIZES:
        message = os.urandom(size)
        times_ms = []

        for _ in range(ITERATIONS):
            start = time.perf_counter()
            hmac.new(key, message, hashlib.sha256).digest()
            elapsed = (time.perf_counter() - start) * 1000
            times_ms.append(elapsed)

        avg_ms = mean(times_ms)
        std_ms = stdev(times_ms) if len(times_ms) > 1 else 0.0
        size_mb = size / (1024 * 1024)
        throughput_mbps = (size / (1024 * 1024)) / (avg_ms / 1000) if avg_ms > 0 else 0

        results.append({
            "size_bytes": size,
            "size_label": f"{size_mb:.2f} MB" if size >= 1024 * 1024 else f"{size / 1024:.1f} KB",
            "avg_ms": avg_ms,
            "std_ms": std_ms,
            "throughput_mbps": throughput_mbps,
        })

    return results


def main():
    print("HMAC-SHA256 performance benchmark")
    print(f"Messages per size: {ITERATIONS}")
    print("-" * 60)

    results = run_benchmark()

    for r in results:
        print(
            f"  {r['size_label']:>10}  "
            f"avg: {r['avg_ms']:>8.3f} ms  "
            f"± {r['std_ms']:.3f} ms  "
            f"  ~{r['throughput_mbps']:.2f} MB/s"
        )

    print("-" * 60)
    print("Done.")


if __name__ == "__main__":
    main()
