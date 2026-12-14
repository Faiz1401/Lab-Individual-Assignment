package com.example.lab_individualassignment;

/** One saved electricity bill record. */
public class Bill {
    public long id;
    public int monthIndex;     // 0 = January ... 11 = December
    public String monthName;
    public int units;          // kWh
    public double totalCharges;
    public double rebatePercent;
    public double finalCost;
}
