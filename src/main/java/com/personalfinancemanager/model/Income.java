package com.personalfinancemanager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

// Доход. @JsonCreator: Jackson собирает объект через этот конструктор,
public class Income extends Transaction {
    @JsonCreator
    public Income(@JsonProperty("amount") double amount,
                  @JsonProperty("categoryName") String categoryName,
                  @JsonProperty("date") LocalDate date,
                  @JsonProperty("note") String note) {
        super(amount, categoryName, date, note);
    }
}
