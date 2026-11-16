package com.savindu.savindu_spring;

import java.time.LocalDate;
import java.util.List;

import com.savindu.savindu_spring.PurchaseInsertController.CreatedPurchase;

import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PurchaseHistoryController {

    private final JdbcTemplate jdbcTemplate;

    public PurchaseHistoryController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping(value = "/api/show-purchase-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CreatedPurchase> showPurchaseList() {
        return jdbcTemplate.query("""
                SELECT id, purchase_date, item_name, quantity, total_amount, currency
                FROM purchases
                ORDER BY purchase_date DESC, id DESC
                """, (row, rowNumber) -> new CreatedPurchase(
                row.getLong("id"),
                row.getObject("purchase_date", LocalDate.class),
                row.getString("item_name"),
                row.getInt("quantity"),
                row.getBigDecimal("total_amount"),
                row.getString("currency")));
    }
}
