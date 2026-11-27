package com.zkxproject.my_book2.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.zkxproject.my_book2.common.ApiResponse;
import com.zkxproject.my_book2.dto.TestResponse;
import java.util.Map;

@RestController
public class TestController {

    @GetMapping("/api/test2")
    public ApiResponse test2(){
        TestResponse testResponse = new TestResponse("test","test");
        return ApiResponse.success(testResponse);
    }
}
