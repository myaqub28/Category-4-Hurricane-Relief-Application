package com.model;

/**
 * Categories available when reporting an assignment issue
 * 
 * @author Muhammad Yaqub
 */
public enum IssueType {
    DELAY("Delay"),
    ACCESS_PROBLEM("Access problem"),
    SUPPLY_SHORTAGE("Supply shortage"),
    ADDITIONAL_ASSISTANCE("Additional assistance needed"),
    OTHER("Other");

    private final String displayName;

    IssueType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}