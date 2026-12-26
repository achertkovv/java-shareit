package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.booking.dto.BookingShortDto;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.*;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;

    @Override
    public List<ItemDto> getOwnerItems(Long ownerId) {
        if (!userRepository.existsById(ownerId)) {
            throw new NotFoundException("Пользователь c ID: " + ownerId + " не найден");
        }

        List<Item> items = itemRepository.findByOwnerId(ownerId);
        if (items.isEmpty()) {
            return List.of();
        }

        LocalDateTime now = LocalDateTime.now();
        List<Long> itemIds = items.stream()
                .map(Item::getId)
                .toList();

        Map<Long, List<Booking>> bookingsByItem = bookingRepository
                .findApprovedByOwnerId(ownerId).stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()));

        Map<Long, List<Comment>> commentsByItem = commentRepository
                .findAllByItemIdsWithAuthors(itemIds).stream()
                .collect(Collectors.groupingBy(c -> c.getItem().getId()));

        return items.stream()
                .map(item -> {
                    ItemDto dto = ItemMapper.toItemDto(item);
                    enrichWithBookings(dto,
                            bookingsByItem.getOrDefault(item.getId(), List.of()), now);
                    dto.setComments(
                            commentsByItem.getOrDefault(item.getId(), List.of()).stream()
                                    .map(CommentMapper::toCommentDto)
                                    .collect(Collectors.toList()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private void enrichWithBookings(ItemDto dto, List<Booking> bookings, LocalDateTime now) {
        Booking last = bookings.stream()
                .filter(b -> b.getEnd().isBefore(now))
                .max(Comparator.comparing(Booking::getEnd))
                .orElse(null);

        Booking next = bookings.stream()
                .filter(b -> b.getStart().isAfter(now))
                .min(Comparator.comparing(Booking::getStart))
                .orElse(null);

        dto.setLastBooking(toShort(last));
        dto.setNextBooking(toShort(next));
    }

    private BookingShortDto toShort(Booking b) {
        return b == null ? null : new BookingShortDto(b.getId(), b.getBooker().getId());
    }

    @Override
    @Transactional
    public ItemDto create(Long ownerId, NewItemDto dto) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new NotFoundException("Пользователь c ID: " + ownerId + " не найден"));

        Item item = ItemMapper.toItemForCreate(dto);
        item.setOwner(owner);

        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    @Transactional
    public ItemDto update(Long ownerId, Long itemId, UpdateItemDto dto) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с ID: " + itemId + " не найдена"));

        if (!item.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException("Только владелец может редактировать вещь");
        }

        if (dto.getName() != null) {
            item.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            item.setDescription(dto.getDescription());
        }
        if (dto.getAvailable() != null) {
            item.setAvailable(dto.getAvailable());
        }

        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    public ItemDto getById(Long itemId, Long userId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с ID: " + itemId + " не найдена"));

        ItemDto dto = ItemMapper.toItemDto(item);

        // комментарии видны всем
        dto.setComments(commentRepository
                .findAllByItemIdsWithAuthors(List.of(itemId)).stream()
                .map(CommentMapper::toCommentDto)
                .collect(Collectors.toList()));

        // бронирования — только владельцу
        if (item.getOwner().getId().equals(userId)) {
            List<Booking> bookings = bookingRepository.findApprovedByOwnerId(userId).stream()
                    .filter(b -> b.getItem().getId().equals(itemId))
                    .collect(Collectors.toList());
            enrichWithBookings(dto, bookings, LocalDateTime.now());
        }
        return dto;
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        return itemRepository.searchAvailableByText(text.trim()).stream()
                .map(ItemMapper::toItemDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentDto addComment(Long userId, Long itemId, NewCommentDto dto) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь c ID: " + userId + " не найден"));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с ID: " + itemId + " не найдена"));

        // пользователь должен был брать вещь в аренду, и аренда уже завершена
        boolean hasCompletedApprovedBooking = bookingRepository.existsCompletedBooking(
                userId, itemId, BookingStatus.APPROVED, LocalDateTime.now());
        if (!hasCompletedApprovedBooking) {
            throw new BadRequestException("Комментарий можно оставить только после завершённой аренды");
        }

        Comment comment = new Comment();
        comment.setText(dto.getText());
        comment.setItem(item);
        comment.setAuthor(author);
        comment.setCreated(LocalDateTime.now());

        return CommentMapper.toCommentDto(commentRepository.save(comment));
    }
}

