package com.example.delta.controller;

import com.example.delta.dto.CustomerRequestDto;
import com.example.delta.dto.IngestionResponseDto;
import com.example.delta.service.CustomerIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerIngestionController {
    private CustomerIngestionService service;

    @PostMapping("injest")
    public IngestionResponseDto injest(@RequestBody List<CustomerRequestDto> request){

        return service.ingestCustomers(request);
    }

}
