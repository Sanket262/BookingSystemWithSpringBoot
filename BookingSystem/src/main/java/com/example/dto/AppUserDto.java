
package com.example.dto;

import com.example.entity.Role;
import lombok.*;
import java.util.Set;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppUserDto {
    private Long id;
    private String username;
    private Set<Role> roles;
}

