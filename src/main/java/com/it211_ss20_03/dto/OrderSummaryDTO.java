package com.it211_ss20_03.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSummaryDTO {

    private Double totalSpent;

    private List<String> purchasedItems;
}