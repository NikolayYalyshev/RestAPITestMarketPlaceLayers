package org.example.models.adress;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RequestAddressDto(        String title,
                                        String city,
                                        String street,
                                        String building,
                                        String apartment,
                                        String postalCode,
                                        String recipientName,
                                        String phone,
                                        boolean isDefault,
                                        String createdAt) {
}
