package com.example.springboot.common;

public enum OrderEnum {
    PENDING("等待通过"),

    SHIPPED("已通过");

    public String state;
    OrderEnum(String state) {
        this.state = state;
    }
}
