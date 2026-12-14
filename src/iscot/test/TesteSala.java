package iscot.test;

import iscot.client.actuators.Light;
import iscot.client.deciders.LightingDecider;
import iscot.client.sensors.LightSensor;
import iscot.server.IscoTServer;

// Arranca o teste da sala de uma só vez, cada componente na sua thread.
// Só para testar: na demonstração final, cada componente corre no seu próprio processo.
public class TesteSala {

	public static void main(String[] args) throws InterruptedException {
		arrancar("Servidor", () -> IscoTServer.main(new String[] {}));
		Thread.sleep(1000); // dar tempo ao servidor para abrir o porto

		arrancar("Decisor", () -> LightingDecider.main(new String[] { "localhost", "8080", "LivingRoom" }));
		Thread.sleep(500);

		arrancar("Luz Teto", () -> Light.main(new String[] { "localhost", "8080", "LivingRoom", "Teto" }));
		arrancar("Luz Candeeiro", () -> Light.main(new String[] { "localhost", "8080", "LivingRoom", "Candeeiro" }));
		Thread.sleep(500);

		arrancar("Sensor", () -> LightSensor.main(new String[] { "localhost", "8080", "LivingRoom" }));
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