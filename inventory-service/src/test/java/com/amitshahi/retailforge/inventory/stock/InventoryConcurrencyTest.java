package com.amitshahi.retailforge.inventory.stock;

import static org.assertj.core.api.Assertions.assertThat;

import com.amitshahi.retailforge.inventory.TestcontainersConfiguration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Import(TestcontainersConfiguration.class)
class InventoryConcurrencyTest {

    private static final int BUYERS = 10;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void lastItem_onlyOneConcurrentBuyerWins() throws Exception {
        setStock("RF-HOM-001", 1);

        List<Throwable> failures = reserveConcurrently("RF-HOM-001", BUYERS);

        assertThat(failures).hasSize(BUYERS - 1).allMatch(InsufficientStockException.class::isInstance);
        assertThat(stockOf("RF-HOM-001")).containsEntry("available", 0).containsEntry("reserved", 1);
    }

    @Test
    void plentyOfStock_everyConcurrentBuyerSucceeds() throws Exception {
        setStock("RF-BED-001", 48);

        List<Throwable> failures = reserveConcurrently("RF-BED-001", BUYERS);

        assertThat(failures).isEmpty();
        assertThat(stockOf("RF-BED-001"))
                .containsEntry("available", 48 - BUYERS)
                .containsEntry("reserved", BUYERS);
    }

    /** Fires `buyers` reservations of 1 unit at the same instant. Returns the exception each loser got. */
    private List<Throwable> reserveConcurrently(String sku, int buyers) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(buyers);
        CountDownLatch ready = new CountDownLatch(buyers);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Void>> results = new ArrayList<>();

        for (int i = 0; i < buyers; i++) {
            results.add(pool.submit((Callable<Void>) () -> {
                ready.countDown(); // "I'm at the starting line"
                go.await(); // wait for the starting gun
                inventoryService.reserve(sku, 1);
                return null;
            }));
        }

        ready.await(); // every thread is at the line
        go.countDown(); // 🔫 all go at once

        List<Throwable> failures = new ArrayList<>();
        for (Future<Void> result : results) {
            try {
                result.get(30, TimeUnit.SECONDS);
            } catch (ExecutionException e) {
                failures.add(e.getCause());
            }
        }
        pool.shutdown();
        return failures;
    }

    private void setStock(String sku, int available) {
        jdbcTemplate.update("UPDATE inventory SET available = ?, reserved = 0 WHERE sku = ?", available, sku);
    }

    private Map<String, Object> stockOf(String sku) {
        return jdbcTemplate.queryForMap("SELECT available, reserved FROM inventory WHERE sku = ?", sku);
    }
}
