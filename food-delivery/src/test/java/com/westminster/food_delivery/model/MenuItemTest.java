package com.westminster.food_delivery.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Tests that the MenuItem setters protect the private fields (encapsulation)
class MenuItemTest {

    @Test
    void setPrice_negativeValue_throwsIllegalArgument() {
        MenuItem item = new MenuItem();

        assertThrows(IllegalArgumentException.class, () -> item.setPrice(-1.0));
    }

    @Test
    void setName_emptyValue_throwsIllegalArgument() {
        MenuItem item = new MenuItem();

        assertThrows(IllegalArgumentException.class, () -> item.setName(""));
    }

    @Test
    void constructor_validValues_setsFields() {
        MenuItem item = new MenuItem(1L, "Chicken Curry", 6.50, 1L);

        assertEquals("Chicken Curry", item.getName());
        assertEquals(6.50, item.getPrice(), 0.001);
    }
}