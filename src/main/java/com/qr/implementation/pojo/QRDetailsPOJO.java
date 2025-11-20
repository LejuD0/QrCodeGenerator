package com.qr.implementation.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class QRDetailsPOJO {

	private String name;
	private String email_id;
	private String mobileNo;

	// техника (одно значение)
	private String technique;

	// несколько техник через checkbox
	private List<String> extraTechniques;
}
