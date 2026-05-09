package com.example.delta.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class IngestionResponseDto {

    private int received;
    private int inserted;
    private int skippedExisting;
    private int failed;
}