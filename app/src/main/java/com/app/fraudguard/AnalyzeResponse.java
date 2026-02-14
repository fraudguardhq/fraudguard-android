package com.app.fraudguard;

import java.util.List;

public class AnalyzeResponse {

    private int riskScore;
    private String level;
    private List<String> reasons;
    private List<String> advice;

    public int getRiskScore() { return riskScore; }
    public String getLevel() { return level; }
    public List<String> getReasons() { return reasons; }
    public List<String> getAdvice() { return advice; }
}
