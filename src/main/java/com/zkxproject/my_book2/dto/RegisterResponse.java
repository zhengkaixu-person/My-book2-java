package com.zkxproject.my_book2.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zkxproject.my_book2.common.ApiResponse;

// 这个注释表示 值为null的字段不出现在json中
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RegisterResponse(String username, String recoveryCode,String error) {
}
