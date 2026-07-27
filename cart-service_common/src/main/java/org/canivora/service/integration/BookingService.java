package org.canivora.service.integration;

import org.canivora.dto.booking.BookingDto;
import org.canivora.dto.booking.CheckoutRequestDTO;
import org.canivora.dto.booking.CheckoutResponseDTO;
import java.util.List;

public interface BookingService {
    List<BookingDto> findBookingByProductId(String productId);
    CheckoutResponseDTO checkoutBooking(CheckoutRequestDTO checkoutDto, String userId);
	CheckoutResponseDTO findBookingByUserId(String userId);
}
