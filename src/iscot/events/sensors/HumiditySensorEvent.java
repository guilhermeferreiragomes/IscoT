package iscot.events.sensors;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class HumiditySensorEvent extends SensorEvent {

	private final double humidity;

	public HumiditySensorEvent(double humidity, Areas area) {
		super(area);
		if (humidity < 0 || humidity > 100) {
			throw new IllegalArgumentException("A humidade deve estar entre 0 e 100%.");
		}
		this.humidity = humidity;
	}

	public double getHumidity() {
		return humidity;
	}

	@Override
	public String toString() {
		return "HumiditySensorEvent [humidity=" + humidity + ", area=" + getArea() + ", getType()=" + getType() + "]";
	}
}
