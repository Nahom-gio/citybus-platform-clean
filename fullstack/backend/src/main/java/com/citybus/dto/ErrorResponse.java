package com.citybus.dto;

public class ErrorResponse {
    private final int code;
    private final String msg;

    public ErrorResponse(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
