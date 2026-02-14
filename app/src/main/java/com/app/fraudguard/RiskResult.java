package com.app.fraudguard;

import java.util.ArrayList;
import java.util.List;

public class RiskResult {
    public final int score;
    public final RiskLevel level;
    public final List<String> reasons;

    public RiskResult(int score, RiskLevel level, List<String> reasons) {
        this.score = score;
        this.level = level;
        this.reasons = reasons;
    }

    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }
}
