package pealmart.service;

import org.junit.jupiter.api.Test;
import pealmart.app.SampleData;
import pealmart.domain.Sale;
import pealmart.pricing.DefaultPricingStrategy;
import pealmart.receipt.ReceiptFactory;
import pealmart.repository.InMemoryInventoryRepository;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * NFR1 (Performance, Statement 11): with at least 1,000 preloaded items, each
 * of ten successive item lookups completes within 2 seconds. The lookup is item
 * identification + stock verification (UC14) in ProcessSaleService.addItem. The
 * printed table is the evidence to copy into the report (also record the
 * CPU/RAM/Java version of the test computer).
 */
class PerformanceNfrTest {
	private static final long LIMIT_MS = 2000;

	@Test
	void tenSuccessiveLookupsWith1000ItemsEachTakeAtMostTwoSeconds() {
		InMemoryInventoryRepository repo = new InMemoryInventoryRepository();
		SampleData.loadBulkItems(repo, 1000);
		assertEquals(1000, repo.findAll().size());
		ProcessSaleService sales = new ProcessSaleService(repo,
				new DefaultPricingStrategy(BigDecimal.ZERO, BigDecimal.ZERO), new ReceiptFactory());

		int[] positions = { 1, 111, 222, 333, 444, 555, 666, 777, 888, 1000 };
		System.out.println("NFR1 lookup test (1,000 items) - Java " + System.getProperty("java.version") + ", "
				+ System.getProperty("os.name"));
		for (int i = 0; i < positions.length; i++) {
			String id = String.format("B%05d", positions[i]);
			Sale sale = sales.startSale();
			long start = System.nanoTime();
			sales.addItem(sale.getSaleId(), id, 1);
			long ms = (System.nanoTime() - start) / 1_000_000;
			System.out.printf("Lookup %2d | %s | %d ms | %s%n", i + 1, id, ms, ms <= LIMIT_MS ? "PASS" : "FAIL");
			assertTrue(ms <= LIMIT_MS, "Lookup " + (i + 1) + " took " + ms + " ms");
		}
	}
}
