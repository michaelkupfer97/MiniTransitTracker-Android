package com.example.minitransit.model;

public class Stop {
    private Station station;     // ✅ שם תחנה + פרטים
    private String departure;    // ✅ זמן יציאה (ISO)
    private String arrival;      // ✅ זמן הגעה (ISO)
    private Prognosis prognosis; // ✅ איחורים/שינויים

    public Station getStation() {
        return station;
    }

    public String getDeparture() {
        return departure;
    }

    public String getArrival() {
        return arrival;
    }

    public Prognosis getPrognosis() {
        return prognosis;
    }
}
