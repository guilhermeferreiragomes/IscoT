package iscot.events.sensors;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class LightSensorEvent extends SensorEvent {

	private final double light;

	public LightSensorEvent(double light, Areas area) {
		super(area);
		if (light < 0) {
			throw new IllegalArgumentException("A luminosidade não pode ser negativa.");
		}
		this.light = light;
	}

	public double getLight() {
		return light;
	}

	@Override
	public String toString() {
		return "LightSensorEvent [light=" + light + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
