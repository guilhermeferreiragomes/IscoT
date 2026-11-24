package iscot.events.sensors;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class GroundMoistureSensorEvent extends SensorEvent {

	private final double moisture;

	public GroundMoistureSensorEvent(double moisture, Areas area) {
		super(area);
		if (moisture < 0 || moisture > 100) {
			throw new IllegalArgumentException("A humidade do solo deve estar entre 0 e 100%.");
		}
		this.moisture = moisture;
	}

	public double getMoisture() {
		return moisture;
	}

	@Override
	public String toString() {
		return "GroundMoistureSensorEvent [moisture=" + moisture + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
