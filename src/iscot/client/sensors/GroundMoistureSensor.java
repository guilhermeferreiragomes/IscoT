package iscot.client.sensors;

import iscot.events.sensors.GroundMoistureSensorEvent;

public class GroundMoistureSensor {
	public static void main(String[] args) {
		Sensor.launch(args, "GroundMoistureSensor", "☘", "Humidade do solo", "%", 0, 100, 1, 50, 700,
				(valor, area) -> new GroundMoistureSensorEvent(valor, area));
	}
}