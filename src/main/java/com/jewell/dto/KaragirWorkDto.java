package com.jewell.dto;

import lombok.Data;

@Data
public class KaragirWorkDto {

	private Long id;
	private Long karagirId;

	private String productName;

	private double issueWeight;
	private double returnWeight;
	private double wastage;

	private double labourCharge;
}