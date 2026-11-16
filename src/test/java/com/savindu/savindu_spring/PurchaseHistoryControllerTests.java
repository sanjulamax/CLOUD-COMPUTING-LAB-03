package com.savindu.savindu_spring;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;

import com.savindu.savindu_spring.PurchaseInsertController.CreatedPurchase;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PurchaseHistoryControllerTests {

    @Test
    void returnsPurchaseFromDatabaseInExistingJsonFormat() throws Exception {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        ResultSet row = mock(ResultSet.class);
        when(row.getLong("id")).thenReturn(42L);
        when(row.getObject("purchase_date", LocalDate.class)).thenReturn(LocalDate.of(2026, 11, 16));
        when(row.getString("item_name")).thenReturn("External SSD");
        when(row.getInt("quantity")).thenReturn(2);
        when(row.getBigDecimal("total_amount")).thenReturn(new BigDecimal("12500.50"));
        when(row.getString("currency")).thenReturn("LKR");
        when(jdbcTemplate.query(contains("FROM purchases"), ArgumentMatchers.<RowMapper<CreatedPurchase>>any()))
                .thenAnswer(invocation -> {
                    RowMapper<CreatedPurchase> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(row, 0));
                });

        MockMvcBuilders.standaloneSetup(new PurchaseHistoryController(jdbcTemplate)).build()
                .perform(get("/api/show-purchase-list"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [{"id":42,"purchaseDate":"2026-11-16","itemName":"External SSD",
                          "quantity":2,"totalAmount":12500.50,"currency":"LKR"}]
                        """));
    }
}
