
package com.retailconnect.service;

import java.math.BigDecimal;

public interface ProductGateway {

	ProductDetails getProduct(Long productId);

	void reduceStock(Long productId, int quantity);

	class ProductDetails {

		private final Long id;
		private final String name;
		private final BigDecimal price;
		private final Integer stock;
		private final boolean active;

		public ProductDetails(Long id, String name, BigDecimal price,
				Integer stock, boolean active) {
			this.id = id;
			this.name = name;
			this.price = price;
			this.stock = stock;
			this.active = active;
		}

		public Long getId() {
			return id;
		}

		public String getName() {
			return name;
		}

		public BigDecimal getPrice() {
			return price;
		}

		public Integer getStock() {
			return stock;
		}

		public boolean isActive() {
			return active;
		}
	}
}
