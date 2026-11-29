package pealmart.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pealmart.domain.*;
import pealmart.pricing.*;
import pealmart.receipt.ReceiptFactory;
import pealmart.repository.InMemoryInventoryRepository;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SaleWithPricingTest {
	InMemoryInventoryRepository repo;
	AddGoodsService add;

	@BeforeEach
	void setup() {
		repo = new InMemoryInventoryRepository();
		add = new AddGoodsService(repo);
		add.addGoods("A1", "B1", "Apple", new BigDecimal("10"), 10, "Farm", "Qatar", null, "");
	}

	@Test
	void pricingStrategyCanBeSwappedWithoutChangingSaleProcessing() {
		ProcessSaleService noDiscount = new ProcessSaleService(repo,
				new DefaultPricingStrategy(BigDecimal.ZERO, BigDecimal.ZERO), new ReceiptFactory());
		Sale s1 = noDiscount.startSale();
		noDiscount.addItem(s1.getSaleId(), "A1", 2);
		assertEquals(new BigDecimal("20.00"), noDiscount.confirm(s1.getSaleId()).total());

		ProcessSaleService withRules = new ProcessSaleService(repo,
				new DefaultPricingStrategy(new BigDecimal("0.10"), new BigDecimal("0.05")), new ReceiptFactory());
		Sale s2 = withRules.startSale();
		withRules.addItem(s2.getSaleId(), "A1", 2);
		assertEquals(new BigDecimal("18.90"), withRules.confirm(s2.getSaleId()).total());
		assertEquals(6, repo.findById("A1").orElseThrow().getAvailableQuantity());
	}

	@Test
	void pricingPolicyFailureLeavesStockUnchangedAndSalePending() {
		ProcessSaleService sales = new ProcessSaleService(repo, PricingStrategyFactory.unavailable("test"),
				new ReceiptFactory());
		Sale s = sales.startSale();
		sales.addItem(s.getSaleId(), "A1", 3);
		assertThrows(PricingPolicyException.class, () -> sales.calculate(s.getSaleId()));
		assertThrows(PricingPolicyException.class, () -> sales.confirm(s.getSaleId()));
		assertEquals(10, repo.findById("A1").orElseThrow().getAvailableQuantity());
		assertEquals(1, repo.getMovements().size()); // only the original Add Goods movement
		assertEquals(SaleStatus.PENDING, s.getStatus());
		assertTrue(sales.findReceipt(s.getSaleId()).isEmpty());
	}
}
