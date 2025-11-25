package com.qr.implementation.pojo;

import lombok.Data;

@Data
public class QRDetailsPOJO {
	private String supplier;
	private String productName;
	private Double price;
	private String mobileNo;  // контактный номер
	private String category;
	private String details;
}
