package ru.practicum.shareit.booking;

// Получение списка всех бронирований текущего пользователя
public enum BookingState {
    ALL, // все
    CURRENT, // текущие
    PAST, // завершённые
    FUTURE, // будущие
    WAITING, // ожидающие подтверждения
    REJECTED // отклонённые
}
