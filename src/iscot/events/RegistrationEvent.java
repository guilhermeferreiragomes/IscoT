package iscot.events;

import iscot.enums.Areas;
import iscot.enums.Type;

public class RegistrationEvent extends Event {

	public RegistrationEvent(Type type, Areas area) {
		super(area, type);
	}

	@Override
	public String toString() {
		return "RegistrationEvent [area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
