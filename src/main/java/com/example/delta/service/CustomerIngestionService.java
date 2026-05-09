package com.example.delta.service;

import com.example.delta.dto.CustomerRequestDto;
import com.example.delta.dto.IngestionResponseDto;
import com.example.delta.entity.Country;
import com.example.delta.entity.Customer;
import com.example.delta.entity.CustomerStatus;
import com.example.delta.repo.CountryRepository;
import com.example.delta.repo.CustomerRepository;
import com.example.delta.repo.CustomerStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerIngestionService {
    private final CountryRepository countryRepository;
    private final CustomerRepository customerRepository;
    private final CustomerStatusRepository customerStatusRepository;

    @Transactional
    public IngestionResponseDto ingestCustomers(List<CustomerRequestDto> request) {
        int received = request.size();
        int failed = 0;
        //1: remove duplicates from input request
        Map<String, CustomerRequestDto> uniqueInput = request.stream().collect(Collectors.toMap(c -> c.getExternalId().toUpperCase(), Function.identity()));
        List<CustomerRequestDto> uniqueRequest = new ArrayList<>(uniqueInput.values());

        //2: Load look up
        Map<String, Country> countryMap = countryRepository.findAll().stream().collect(Collectors.toMap(c -> c.getCode().toUpperCase(), Function.identity()));

        Map<String, CustomerStatus> customerStatusMap = customerStatusRepository.findAll().stream().collect(Collectors.toMap(c -> c.getCode().toUpperCase(), Function.identity()));

        //3: Fetch existing externalIds
        List<String> externalIds = uniqueRequest.stream().map(CustomerRequestDto::getExternalId).toList();
        Set<String> existingExternalIds = customerRepository.findByExternalIdIn(externalIds).stream().map(Customer::getExternalId).map(String::toLowerCase).collect(Collectors.toSet());


        // 4: Build delta records
        List<Customer> customersToInsert = new ArrayList<>();

        for (CustomerRequestDto dto : uniqueRequest) {

            // already exists → skip
            if (existingExternalIds.contains(dto.getExternalId().toLowerCase())) {
                continue;
            }

            // resolve country lookup
            Country country = countryMap.get(dto.getCountryCode().toUpperCase());

            // resolve status lookup
            CustomerStatus status = customerStatusMap.get(dto.getStatusCode().toUpperCase());

            // invalid lookup handling
            if (country == null || status == null) {
                failed++;
                continue;
            }

            // build customer entity
            Customer customer = new Customer();

            customer.setExternalId(dto.getExternalId());

            customer.setName(dto.getName());

            customer.setEmail(dto.getEmail());

            customer.setCountry(country);

            customer.setStatus(status);

            customer.setCreatedAt(LocalDateTime.now());

            customersToInsert.add(customer);
        }


        // 5: Insert only delta records
        customerRepository.saveAll(customersToInsert);

        int inserted = customersToInsert.size();

        int skippedExisting = received - inserted - failed;

        return new IngestionResponseDto(received, inserted, skippedExisting, failed);
    }
}
