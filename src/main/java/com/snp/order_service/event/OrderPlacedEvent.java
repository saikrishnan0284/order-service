package com.snp.order_service.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class OrderPlacedEvent {
	String orderNumber;
	String email;
	String firstName;
	String lastName;

	@Override
	public String toString() {
		return "OrderPlacedEvent [orderNumber=" + orderNumber + ", email=" + email + ", firstName=" + firstName
				+ ", lastName=" + lastName + "]";
	}

}
