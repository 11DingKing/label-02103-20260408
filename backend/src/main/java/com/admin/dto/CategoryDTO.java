package com.admin.dto;

import lombok.Data;

@Data
public class CategoryDTO {
    private String name;
    private String description;
    private Integer sort;
    private String status;
}
