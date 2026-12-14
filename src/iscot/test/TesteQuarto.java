package iscot.test;

import iscot.client.actuators.AirConditioner;
import iscot.client.actuators.Ventilator;
import iscot.client.deciders.TemperatureDecider;
import iscot.client.deciders.VentilationDecider;
import iscot.client.sensors.HumiditySensor;
import iscot.client.sensors.TemperatureSensor;
import iscot.server.IscoTServer;

// Quarto: temperatura + humidade -> ar condicionado + ventilador.
public class TesteQuarto {

	private static final String[] Q = { "localhost", "8080", "Bedroom" };

	public static void main(String[] args) throws InterruptedException {
		arrancar("Servidor", () -> IscoTServer.main(new String[] {}));
		Thread.sleep(1000);

		arrancar("Decisor temperatura", () -> TemperatureDecider.main(Q));
		arrancar("Decisor ventilação", () -> VentilationDecider.main(Q));
		Thread.sleep(500);

		arrancar("AC", () -> AirConditioner.main(Q));
		arrancar("Ventilador", () -> Ventilator.main(Q));
		Thread.sleep(500);

		arrancar("Sensor temperatura", () -> TemperatureSensor.main(Q));
		arrancar("Sensor humidade", () -> HumiditySensor.main(Q));
	}

	private static void arrancar(String nome, Arranque arranque) {
		new Thread(() -> {
			try {
				arranque.correr();
			} catch (Exception e) {
				System.out.println(nome + " falhou: " + e);
			}
		}, nome).start();
	}

	private interface Arranque {
		void correr() throws Exception;
	}
}