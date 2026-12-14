package iscot.client.sensors;

import iscot.events.sensors.HumiditySensorEvent;

public class HumiditySensor {
	public static void main(String[] args) {
		Sensor.launch(args, "HumiditySensor", "☁", "Humidade do ar", "%", 0, 100, 1, 50, 500,
				(valor, area) -> new HumiditySensorEvent(valor, area));
	}
}