package org.canivora.serviceimpl.integration;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.booking.BookingDto;
import org.canivora.dto.booking.CheckoutRequestDTO;
import org.canivora.dto.booking.CheckoutResponseDTO;
import org.canivora.enums.Domain;
import org.canivora.feignclients.BookingServiceClient;
import org.canivora.service.integration.BookingService;
import org.canivora.utils.CommonUtil;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingServiceClient bookingServiceClient;

    @Override
    public List<BookingDto> findBookingByProductId(String productId) {
        RequestWrapperDTO<String, List<BookingDto>> localeDtoRequestWrapperDTO = bookingServiceClient.findBookingByProductId(productId);
        if (!CommonUtil.isNullOrEmpty(localeDtoRequestWrapperDTO.getErrors())) {
//            throw new CustomGlobalException(localeDtoRequestWrapperDTO.getErrors().iterator().next().getCode(),
//                    localeDtoRequestWrapperDTO.getErrors().iterator().next().getMessage());
            return null;
        }
        return localeDtoRequestWrapperDTO.getResponse().get(Domain.BOOKING.getDescription());
    }

	@Override
	public CheckoutResponseDTO checkoutBooking(CheckoutRequestDTO checkoutDto, String userId) {
		RequestWrapperDTO<CheckoutRequestDTO, CheckoutResponseDTO> checkoutBooking =
				bookingServiceClient.checkoutBooking(checkoutDto, userId);
        if (!CommonUtil.isNullOrEmpty(checkoutBooking.getErrors())) {
//            throw new CustomGlobalException(localeDtoRequestWrapperDTO.getErrors().iterator().next().getCode(),
//                    localeDtoRequestWrapperDTO.getErrors().iterator().next().getMessage());
            return null;
        }
        return checkoutBooking.getResponse().get(Domain.BOOKING.getDescription());
	}
	
	@Override
	public CheckoutResponseDTO findBookingByUserId(String userId) {
		RequestWrapperDTO<String, CheckoutResponseDTO> userBooking =
				bookingServiceClient.findBookingByUserId(userId);
        if (!CommonUtil.isNullOrEmpty(userBooking.getErrors())) {
//            throw new CustomGlobalException(localeDtoRequestWrapperDTO.getErrors().iterator().next().getCode(),
//                    localeDtoRequestWrapperDTO.getErrors().iterator().next().getMessage());
            return null;
        }
        return userBooking.getResponse().get(Domain.BOOKING.getDescription());
	}
}
