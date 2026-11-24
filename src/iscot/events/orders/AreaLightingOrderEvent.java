package iscot.events.orders;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

public class AreaLightingOrderEvent extends HighLevelOrderEvent {

	private final boolean state;

	public AreaLightingOrderEvent(boolean state, Areas area) {
		super(area);
		this.state = state;
	}

	public boolean getState() {
		return state;
	}

	@Override
	public String toString() {
		return "AreaLightingOrderEvent [state=" + state + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
