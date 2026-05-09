package com.example.delta.dto;

import lombok.Data;

@Data
public class CustomerRequestDto {

    private String externalId;
    private String name;
    private String email;
    private String countryCode;
    private String statusCode;
}