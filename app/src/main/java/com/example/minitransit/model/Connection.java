package com.example.minitransit.model;

import java.util.List;

public class Connection {
    private Stop from;          // נקודת יציאה (כבר קיים לנו Stop)
    private Stop to;            // נקודת יעד
    private String duration;    // "00d00:43:00"
    private List<String> products; // סוגי קווים (IC, IR, S וכו')

    public Stop getFrom() {
        return from;
    }

    public Stop getTo() {
        return to;
    }

    public String getDuration() {
        return duration;
    }

    public List<String> getProducts() {
        return products;
    }
}
