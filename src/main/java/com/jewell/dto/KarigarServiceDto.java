package com.jewell.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KarigarServiceDto 
{
    private Long id;
    
    private String name;

	private String phone;

	private String address;

	private String specialization;
}
