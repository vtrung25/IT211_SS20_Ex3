package com.it211_ss20_03.controller;

import com.it211_ss20_03.dto.OrderSummaryDTO;
import com.it211_ss20_03.service.OrderSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderSummaryService orderSummaryService;

    @GetMapping("/my-summary")
    public ResponseEntity<OrderSummaryDTO> getMySummary() {
        return ResponseEntity.ok(orderSummaryService.getMySummary());
    }
}