
package com.example.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResourceDto {
    private Long id;
    private String name;
    private String type;
    private String description;
    private Integer capacity;
    private boolean active;
}
