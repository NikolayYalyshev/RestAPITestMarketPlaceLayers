package org.example.models.adress;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PickupPointDto(
        String id,
        String code,
        String city,
        String address,
        String workHours,
        boolean active
) {}
