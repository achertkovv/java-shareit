package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.UpdateItemDto;

import java.util.List;

public interface ItemService {
    ItemDto create(Long ownerId, UpdateItemDto dto);

    ItemDto update(Long ownerId, Long itemId, UpdateItemDto dto);

    ItemDto getById(Long itemId);

    List<ItemDto> getOwnerItems(Long ownerId);

    List<ItemDto> search(String text);
}
