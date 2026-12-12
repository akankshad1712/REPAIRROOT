
package com.repairroot.repair.service;

import com.repairroot.product.domain.Product;
import com.repairroot.product.repository.ProductRepository;
import com.repairroot.repair.api.RepairRequest;
import com.repairroot.repair.domain.RepairRecord;
import com.repairroot.repair.repository.RepairRecordRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RepairConcurrencyIntegrationTest {

    @Autowired
    private ProductRepository products;

    @Autowired
    private RepairRecordRepository repairs;

    @Autowired
    private RepairService service;

    @Test
    void concurrentRepairRequestsPreserveHashChain() throws Exception {

        int workerCount = 8;

        Product product = products.saveAndFlush(
                new Product(
                        "RR-CONCURRENCY-" + UUID.randomUUID(),
                        "Concurrency Test Product",
                        "REPAIRROOT",
                        "LOCK-TEST"
                )
        );

        UUID productId = product.getId();

        ExecutorService executor =
                Executors.newFixedThreadPool(workerCount);

        CountDownLatch ready = new CountDownLatch(workerCount);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < workerCount; i++) {

                final int requestNumber = i;

                Future<?> future = executor.submit(() -> {
                    ready.countDown();

                    if (!start.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException(
                                "Concurrent test start timed out"
                        );
                    }

                    return service.append(
                            productId,
                            new RepairRequest(
                                    "Technician-" + requestNumber,
                                    "Concurrent diagnosis " + requestNumber,
                                    "Concurrent repair " + requestNumber,
                                    List.of("Component-" + requestNumber)
                            )
                    );
                });

                futures.add(future);
            }

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS),
                    "Not all workers became ready"
            );

            start.countDown();

            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }

        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(
                    executor.awaitTermination(10, TimeUnit.SECONDS),
                    "Executor did not terminate"
            );
        }

        List<RepairRecord> history =
                repairs.findAllByProductIdOrderByCreatedAtAsc(productId);

        assertEquals(
                workerCount,
                history.size(),
                "Every concurrent repair request must be stored"
        );

        String expectedPrevious = HashChain.GENESIS;

        for (RepairRecord record : history) {

            assertEquals(
                    expectedPrevious,
                    record.getPreviousHash(),
                    "Repair history contains a broken hash link"
            );

            expectedPrevious = record.getRecordHash();
        }

        assertTrue(
                service.verify(productId),
                "Final concurrent repair history must pass integrity verification"
        );
    }
}
