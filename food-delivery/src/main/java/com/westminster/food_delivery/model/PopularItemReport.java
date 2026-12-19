package com.westminster.food_delivery.model;

// One line of the popular items report: an item name and how many times it was ordered
public class PopularItemReport {

    private String itemName;
    private long timesOrdered;

    public PopularItemReport() {
    }

    public PopularItemReport(String itemName, long timesOrdered) {
        this.itemName = itemName;
        this.timesOrdered = timesOrdered;
    }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public long getTimesOrdered() { return timesOrdered; }
    public void setTimesOrdered(long timesOrdered) { this.timesOrdered = timesOrdered; }
}