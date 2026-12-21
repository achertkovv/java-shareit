package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateItemDto {
    @Pattern(regexp = ".*\\S.*", message = "Название не может быть пустым")
    private String name;
    @Pattern(regexp = ".*\\S.*", message = "Описание не может быть пустым")
    private String description;
    private Boolean available;
}
