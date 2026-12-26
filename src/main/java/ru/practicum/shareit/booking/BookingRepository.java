package ru.practicum.shareit.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    // Все брони пользователя-арендатора, с fetch item и booker
    @Query("select b from Booking b " +
            "join fetch b.item " +
            "join fetch b.booker " +
            "where b.booker.id = :bookerId " +
            "order by b.start desc")
    List<Booking> findAllByBookerIdWithDetails(@Param("bookerId") Long bookerId);

    // Все брони вещей владельца, с fetch item, owner и booker
    @Query("select b from Booking b " +
            "join fetch b.item i " +
            "join fetch i.owner " +
            "join fetch b.booker " +
            "where i.owner.id = :ownerId " +
            "order by b.start desc")
    List<Booking> findAllByOwnerIdWithDetails(@Param("ownerId") Long ownerId);

    // Одна бронь с fetch item, owner и booker (для approveBooking / getBookingById)
    @Query("select b from Booking b " +
            "join fetch b.item i " +
            "join fetch i.owner " +
            "join fetch b.booker " +
            "where b.id = :id")
    Optional<Booking> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT b FROM Booking b " +
            "JOIN FETCH b.booker " +
            "JOIN FETCH b.item i " +
            "WHERE i.owner.id = :ownerId " +
            "AND b.status = ru.practicum.shareit.booking.BookingStatus.APPROVED")
    List<Booking> findApprovedByOwnerId(@Param("ownerId") Long ownerId);

    @Query("select count(b) > 0 from Booking b " +
            "where b.booker.id = :bookerId " +
            "and b.item.id = :itemId " +
            "and b.status = :status " +
            "and b.end < :now")
    boolean existsCompletedBooking(@Param("bookerId") Long bookerId,
                                   @Param("itemId") Long itemId,
                                   @Param("status") BookingStatus status,
                                   @Param("now") LocalDateTime now);
}