package com.example.joycafe;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static org.junit.Assert.assertEquals;

/**
 * Local unit tests untuk OrderCalculator (Modul 4: App Testing).
 */
@RunWith(JUnit4.class)
public class OrderCalculatorTest {

    private OrderCalculator mCalculator;

    @Before
    public void setUp() {
        mCalculator = new OrderCalculator();
    }

    @Test
    public void calculateTotal_singleItemNoToppingsDineIn() {
        int total = mCalculator.calculateTotal(25000, 1, false, false, false, false);
        assertEquals(25000, total);
    }

    @Test
    public void calculateTotal_multipleItemsWithToppingsAndDelivery() {
        // (28.000 + 5.000 + 7.000) * 2 + 5.000 = 85.000
        int total = mCalculator.calculateTotal(28000, 2, true, true, false, true);
        assertEquals(85000, total);
    }

    @Test(expected = IllegalArgumentException.class)
    public void calculateTotal_zeroQuantityThrowsException() {
        mCalculator.calculateTotal(22000, 0, false, false, false, false);
    }
}
