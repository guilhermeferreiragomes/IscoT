package iscot.client.sensors;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.Arrays;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.ServerConnection;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.sensors.LightSensorEvent;

public class LightSensor {

	public static void main(String[] args) throws ClassNotFoundException {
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

		String ip = args[0];
		int porto = Integer.parseInt(args[1]);
		final ServerConnection sc;

		try {
			sc = new ServerConnection(ip, porto);
			int id = sc.register(Type.SENSOR, areaSensor);
			System.out.println("Registado no servidor com o ID " + id);
		} catch (IOException e) {
			System.out.println("Não foi possivel ligar ao servidor: " + e.getMessage());
			return;
		}

		JFrame janela = new JFrame("Luminosidade em " + areaSensor);
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel painel = new JPanel(new BorderLayout());
		SensorControl sensorControl = new SensorControl("☀", "Luminosidade - " + areaSensor, "lux", 0, 1000, 1, 500,
				valor -> {
					LightSensorEvent event = new LightSensorEvent(valor, areaSensor);
					try {
						sc.send(event);
						System.out.println("Enviado: " + event);
					} catch (IOException e) {
						System.out.println("Erro ao enviar ao servidor: " + e.getMessage());
					}
				});
		painel.add(sensorControl, BorderLayout.CENTER);
		janela.setContentPane(painel);
		janela.pack();
		janela.setLocation(100, 100);
		janela.setVisible(true);
	}
}
