package iscot.events.orders;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

public class AreaIrrigationOrderEvent extends HighLevelOrderEvent {

	private final boolean state;

	public AreaIrrigationOrderEvent(boolean state, Areas area) {
		super(area);
		this.state = state;
	}

	public boolean getState() {
		return state;
	}

	@Override
	public String toString() {
		return "AreaIrrigationOrderEvent [state=" + state + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
