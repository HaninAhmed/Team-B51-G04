package pealmart.app;

import pealmart.domain.InventoryItem;
import pealmart.repository.InventoryRepository;

import java.math.BigDecimal;

public final class SampleData {
	private SampleData() {
	}

	public static void loadDemoItems(InventoryRepository repository) {
		repository.add(new InventoryItem("P1001", "629100000001", "PearlMart Notebook", new BigDecimal("8.50"), 25,
				"PearlMart", "Qatar", null, "Sample item"));
		repository.add(new InventoryItem("P1002", "629100000002", "Blue Pen", new BigDecimal("2.00"), 50, "PearlMart",
				"Qatar", null, "Sample item"));
	}

	
	public static void loadBulkItems(InventoryRepository repository, int count) {
		for (int i = 1; i <= count; i++) {
			repository.add(new InventoryItem(String.format("B%05d", i), String.format("629200%06d", i),
					"Sample Item " + i, BigDecimal.valueOf(1 + (i % 50)), 100, "PearlMart", "Qatar", null,
					"Generated sample item"));
		}
	}
}
