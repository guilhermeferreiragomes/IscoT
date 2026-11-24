package iscot.events.sensors;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class RainSensorEvent extends SensorEvent {

	private final double rain;

	public RainSensorEvent(double rain, Areas area) {
		super(area);
		if (rain < 0) {
			throw new IllegalArgumentException("A chuva não pode ser negativa.");
		}
		this.rain = rain;
	}

	public double getRain() {
		return rain;
	}

	public boolean isRaining() {
		return rain > 0;
	}

	@Override
	public String toString() {
		return "RainSensorEvent [rain=" + rain + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
