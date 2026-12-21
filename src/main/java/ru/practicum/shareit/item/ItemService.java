package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.*;

import java.util.List;

public interface ItemService {
    ItemDto create(Long ownerId, NewItemDto dto);

    ItemDto update(Long ownerId, Long itemId, UpdateItemDto dto);

    ItemDto getById(Long itemId, Long userId);

    List<ItemDto> getOwnerItems(Long ownerId);

    List<ItemDto> search(String text);

    CommentDto addComment(Long userId, Long itemId, NewCommentDto dto);
}
