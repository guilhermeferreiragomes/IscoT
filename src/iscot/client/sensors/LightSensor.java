package iscot.client.sensors;

import iscot.events.sensors.LightSensorEvent;

public class LightSensor {
	public static void main(String[] args) {
		Sensor.launch(args, "LightSensor", "☀", "Luminosidade", "lux", 0, 1000, 1, 500, 100,
				(valor, area) -> new LightSensorEvent(valor, area));
	}
}