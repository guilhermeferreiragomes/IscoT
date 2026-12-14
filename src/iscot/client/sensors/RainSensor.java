package iscot.client.sensors;

import iscot.events.sensors.RainSensorEvent;

public class RainSensor {
	public static void main(String[] args) {
		Sensor.launch(args, "RainSensor", "☂", "Chuva", "mm/h", 0, 50, 1, 0, 900,
				(valor, area) -> new RainSensorEvent(valor, area));
	}
}