package com.billing.dto;

import java.util.ArrayList;
import java.util.List;

public class InvoiceDto {

    private Long customerId;

    private List<InvoiceItemDto> items = new ArrayList<>();

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public List<InvoiceItemDto> getItems() {
		return items;
	}

	public void setItems(List<InvoiceItemDto> items) {
		this.items = items;
	}

}