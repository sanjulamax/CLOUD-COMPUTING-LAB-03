package com.savindu.savindu_spring;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PurchaseInsertController {

    private final JdbcTemplate jdbcTemplate;

    public PurchaseInsertController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping("/api/purchases")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedPurchase createPurchase(@RequestBody NewPurchase purchase) {
        if (purchase.purchaseDate() == null) {
            throw badRequest("purchaseDate is required");
        }
        if (purchase.itemName() == null || purchase.itemName().isBlank()
                || purchase.itemName().strip().length() > 255) {
            throw badRequest("itemName must contain between 1 and 255 characters");
        }
        BigDecimal requestedQuantity = purchase.quantity();
        if (requestedQuantity == null || requestedQuantity.signum() <= 0
                || requestedQuantity.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0
                || requestedQuantity.stripTrailingZeros().scale() > 0) {
            throw badRequest("quantity must be a positive integer");
        }
        int quantity = requestedQuantity.intValueExact();
        BigDecimal amount = purchase.totalAmount();
        if (amount == null || amount.signum() < 0
                || amount.compareTo(new BigDecimal("10000000000")) >= 0
                || amount.stripTrailingZeros().scale() > 2) {
            throw badRequest("totalAmount must be between 0 and 9999999999.99 with at most two decimal places");
        }
        if (purchase.currency() == null || !purchase.currency().matches("[A-Z]{3}")) {
            throw badRequest("currency must be a three-letter uppercase code");
        }

        String itemName = purchase.itemName().strip();
        Long id = jdbcTemplate.queryForObject("""
                INSERT INTO purchases (purchase_date, item_name, quantity, total_amount, currency)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """, Long.class, purchase.purchaseDate(), itemName, quantity, amount, purchase.currency());

        return new CreatedPurchase(id, purchase.purchaseDate(), itemName, quantity,
                amount, purchase.currency());
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    public record NewPurchase(LocalDate purchaseDate, String itemName, BigDecimal quantity,
                              BigDecimal totalAmount, String currency) {
    }

    public record CreatedPurchase(Long id, LocalDate purchaseDate, String itemName, Integer quantity,
                                  BigDecimal totalAmount, String currency) {
    }
}
