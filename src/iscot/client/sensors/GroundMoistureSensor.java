package iscot.client.sensors;

import java.awt.BorderLayout;
import java.util.Arrays;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.events.sensors.GroundMoistureSensorEvent;

public class GroundMoistureSensor {

	public static void main(String[] args) {
		if (args.length != 3) {
			System.err.println("Invalid arguments! Uso: IP PORT Area");
			return;
		}
		Areas area;
		try {
			area = Areas.valueOf(args[2]);
		} catch (IllegalArgumentException e) {
			System.err.println("Área inválida: " + args[2] + ". Valores possíveis: " + Arrays.toString(Areas.values()));
			return;
		}
		final Areas areaSensor = area;

		// TODO fase 4: ligar ao servidor e registar com RegistrationEvent(Type.SENSOR, area)

		JFrame janela = new JFrame("Humidade do solo em " + areaSensor);
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel painel = new JPanel(new BorderLayout());
		SensorControl sensorControl = new SensorControl("☘", "Humidade do solo - " + areaSensor, "%",
				0, 100, 1, 50,
				valor -> {
					GroundMoistureSensorEvent event = new GroundMoistureSensorEvent(valor, areaSensor);
					// TODO fase 5: enviar o evento ao servidor
					System.out.println(event + " -> " + event.getTopicName());
				});
		painel.add(sensorControl, BorderLayout.CENTER);
		janela.setContentPane(painel);
		janela.pack();
		janela.setLocation(100, 700);
		janela.setVisible(true);
	}
}
