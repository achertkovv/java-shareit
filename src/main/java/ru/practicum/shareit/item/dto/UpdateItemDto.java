package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/// Используем два разных ItemDTO - один на входе (не нужен ID), второй на выходе (требуется ID)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateItemDto {
    @NotBlank(message = "Название не может быть пустым")
    private String name;
    @NotBlank(message = "Описание не может быть пустым")
    private String description;
    @NotNull(message = "Поле 'available' необходимо заполнить")
    private Boolean available;
}
