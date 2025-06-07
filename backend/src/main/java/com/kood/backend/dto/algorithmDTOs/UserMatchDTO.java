package com.kood.backend.dto.algorithmDTOs;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data // Adds getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Adds the no-args constructor
@AllArgsConstructor // Adds the all-args constructor
public class UserMatchDTO {
    private String username;
    private int score;
    private List<String> interests;
    private List<String> personalities;
}
