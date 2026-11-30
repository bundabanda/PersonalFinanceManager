package com.personalfinancemanager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

// Расход

public class Expense extends Transaction {
    @JsonCreator
    public Expense(@JsonProperty("amount") double amount,
                   @JsonProperty("categoryName") String categoryName,
                   @JsonProperty("date") LocalDate date,
                   @JsonProperty("note") String note) {
        super(amount, categoryName, date, note);
    }
}
