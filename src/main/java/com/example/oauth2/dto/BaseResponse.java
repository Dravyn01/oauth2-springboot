package com.example.oauth2.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BaseResponse<T> {
    private String status;
    private String message;
    private int statusCode;
    private Instant timestamp = Instant.now();
    private T data;

    public static <T> BaseResponse<T> success(String message, T data) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setStatus("success");
        response.setMessage(message);
        response.setData(data);
        response.setStatusCode(201);

        return response;
    }

    public static <T> BaseResponse<T> error(String message, T data) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setStatus("error");
        response.setMessage(message);
        response.setData(data);
        response.setStatusCode(400);

        return response;
    }
}