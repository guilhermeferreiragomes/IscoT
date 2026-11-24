package iscot.events.sensors;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class TemperatureSensorEvent extends SensorEvent {

	private final double temperature;

	public TemperatureSensorEvent(double temperature, Areas area) {
		super(area);
		this.temperature = temperature;
	}

	public double getTemperature() {
		return temperature;
	}

	@Override
	public String toString() {
		return "TemperatureSensorEvent [temperature=" + temperature + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
