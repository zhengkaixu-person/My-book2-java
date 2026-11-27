package com.zkxproject.my_book2.dto.projectDto;


import java.util.List;

public record ProjectListResponse(String id,
                                  String title,
                                  String summary,
                                  List<String> tags) {
}
