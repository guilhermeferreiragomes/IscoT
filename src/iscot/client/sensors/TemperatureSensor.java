package iscot.client.sensors;

import iscot.events.sensors.TemperatureSensorEvent;

public class TemperatureSensor {
	public static void main(String[] args) {
		Sensor.launch(args, "TemperatureSensor", "℃", "Temperatura", "°C", 0, 45, 1, 20, 300,
				(valor, area) -> new TemperatureSensorEvent(valor, area));
	}
}