package org.canivora.dto;

import java.util.List;

import org.canivora.dto.booking.SlotDto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CheckoutDTO {
	private String bookingId;
    private List<String> slotIds; // List of slot IDs to be booked
    private String date;
    private String orderId;
    private String cartId;
    private List<SlotDto> slotInfo;
}
