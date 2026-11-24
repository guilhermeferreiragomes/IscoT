package iscot.events.orders;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

public class AreaVentilationOrderEvent extends HighLevelOrderEvent {

	private final boolean state;

	public AreaVentilationOrderEvent(boolean state, Areas area) {
		super(area);
		this.state = state;
	}

	public boolean getState() {
		return state;
	}

	@Override
	public String toString() {
		return "AreaVentilationOrderEvent [state=" + state + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
