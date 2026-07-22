package com.oracle.skills.model;

public class ChatResponse {

    private boolean success;

    private String answer;

    private long cost;

    public ChatResponse() {
    }

    public ChatResponse(boolean success,
                        String answer,
                        long cost) {

        this.success = success;
        this.answer = answer;
        this.cost = cost;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public long getCost() {
        return cost;
    }

    public void setCost(long cost) {
        this.cost = cost;
    }
}