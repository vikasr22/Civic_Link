package com.locationbased.corporatecomplaint.pojo;

import lombok.Data;

@Data
public class CrimeLocation {
	private String accuracy;
	private String address;
	private String altitude;
	private String latitude;
	private String longitude;
	private String status;
}
