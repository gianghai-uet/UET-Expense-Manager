package com.expensemanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BudgetTest {

    @Test
    void testIsExceeded_UnderLimit() {
        Budget budget = new Budget("Ăn uống", 2000000.0, "MONTHLY");
        assertFalse(budget.isExceeded(1500000.0));
    }

    @Test
    void testIsExceeded_OverLimit() {
        Budget budget = new Budget("Ăn uống", 2000000.0, "MONTHLY");
        assertTrue(budget.isExceeded(2500000.0));
    }
}
