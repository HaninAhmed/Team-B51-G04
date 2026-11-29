package pealmart.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pealmart.domain.*;
import pealmart.pricing.*;
import pealmart.receipt.ReceiptFactory;
import pealmart.repository.InMemoryInventoryRepository;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class PearlMartWorkflowTest {
	InMemoryInventoryRepository repo;
	AddGoodsService add;
	ProcessSaleService sales;

	@BeforeEach
	void setup() {
		repo = new InMemoryInventoryRepository();
		add = new AddGoodsService(repo);
		sales = new ProcessSaleService(repo, new DefaultPricingStrategy(new BigDecimal("0.10"), new BigDecimal("0.05")),
				new ReceiptFactory());
	}

	@Test
	void addsNewAndExistingStockAndRecordsMovement() {
		InventoryItem i = add.addGoods("A1", "B1", "Apple", new BigDecimal("10"), 5, "Farm", "Qatar", null, "");
		add.addGoods("A1", "B1", "Apple", new BigDecimal("10"), 3, "Farm", "Qatar", null, "");
		assertEquals(8, i.getAvailableQuantity());
		assertEquals(2, repo.getMovements().size());
	}

	@Test
	void rejectsDuplicateBarcodeAndInvalidQuantityWithoutMutation() {
		add.addGoods("A1", "B1", "Apple", new BigDecimal("10"), 5, "Farm", "Qatar", null, "");
		assertThrows(IllegalArgumentException.class,
				() -> add.addGoods("A2", "B1", "Other", BigDecimal.ONE, 2, "", "", null, ""));
		assertThrows(IllegalArgumentException.class,
				() -> add.addGoods("A1", "B1", "Apple", BigDecimal.TEN, 0, "", "", null, ""));
		assertEquals(5, repo.findById("A1").orElseThrow().getAvailableQuantity());
		assertEquals(1, repo.getMovements().size());
	}

	@Test
	void confirmsSaleDeductsExactlyOnceAndCreatesReceipt() {
		add.addGoods("A1", "B1", "Apple", new BigDecimal("10"), 5, "Farm", "Qatar", null, "");
		Sale s = sales.startSale();
		sales.addItem(s.getSaleId(), "B1", 2);
		SalesReceipt receipt = sales.confirm(s.getSaleId());
		assertEquals(new BigDecimal("18.90"), receipt.total());
		assertEquals(3, repo.findById("A1").orElseThrow().getAvailableQuantity());
		assertEquals(1, sales.findReceipt(s.getSaleId()).stream().count());
		assertEquals(2, repo.getMovements().size());
		assertThrows(IllegalStateException.class, () -> sales.confirm(s.getSaleId()));
		assertEquals(3, repo.findById("A1").orElseThrow().getAvailableQuantity());
	}

	@Test
	void cancellingPendingSaleDoesNotChangeStock() {
		add.addGoods("A1", "B1", "Apple", new BigDecimal("10"), 5, "Farm", "Qatar", null, "");
		Sale s = sales.startSale();
		sales.addItem(s.getSaleId(), "A1", 2);
		sales.cancel(s.getSaleId());
		assertEquals(SaleStatus.CANCELLED, s.getStatus());
		assertEquals(5, repo.findById("A1").orElseThrow().getAvailableQuantity());
		assertEquals(1, repo.getMovements().size());
	}

	@Test
	void insufficientStockRejectsSaleAndLeavesStockUnchanged() {
		add.addGoods("A1", "B1", "Apple", new BigDecimal("10"), 2, "Farm", "Qatar", null, "");
		Sale s = sales.startSale();
		assertThrows(IllegalArgumentException.class, () -> sales.addItem(s.getSaleId(), "A1", 3));
		assertEquals(2, repo.findById("A1").orElseThrow().getAvailableQuantity());
	}
}
