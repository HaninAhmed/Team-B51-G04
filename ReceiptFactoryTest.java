package pealmart.receipt;

import org.junit.jupiter.api.Test;
import pealmart.domain.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ReceiptFactoryTest {
	private static Sale pendingSaleWithOneLine() {
		Sale s = new Sale("S-1");
		s.addLine(new SaleLine("A1", "B1", "Apple", 2, new BigDecimal("10.00")));
		s.setAmounts(new BigDecimal("20.00"), new BigDecimal("2.00"), new BigDecimal("0.90"), new BigDecimal("18.90"));
		return s;
	}

	@Test
	void createsReceiptWithSaleLinesAndAmounts() {
		SalesReceipt r = new ReceiptFactory().createFor(pendingSaleWithOneLine());
		assertTrue(r.receiptNumber().startsWith("R-"));
		assertEquals("S-1", r.saleId());
		assertEquals(1, r.lines().size());
		assertEquals(new BigDecimal("18.90"), r.total());
		assertTrue(r.asText().contains("TOTAL: 18.90"));
	}

	@Test
	void refusesEmptyCompletedOrMissingSales() {
		ReceiptFactory f = new ReceiptFactory();
		assertThrows(IllegalStateException.class, () -> f.createFor(new Sale("S-2")));
		assertThrows(IllegalStateException.class, () -> f.createFor(null));
		Sale done = pendingSaleWithOneLine();
		done.complete();
		assertThrows(IllegalStateException.class, () -> f.createFor(done));
	}
}
