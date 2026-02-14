package com.app.fraudguard;

public class AnalyzeRequest {

    private String appPackage;
    private String title;
    private String text;

    public AnalyzeRequest(String appPackage, String title, String text) {
        this.appPackage = appPackage;
        this.title = title;
        this.text = text;
    }
}
