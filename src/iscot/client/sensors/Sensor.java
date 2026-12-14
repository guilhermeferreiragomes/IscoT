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
import iscot.events.SensorEvent;

// liga ao servidor, regista-se e abre a janela.
public class Sensor {

	private Sensor() {
	}

	public interface ReadingFactory {
		SensorEvent create(double valor, Areas area);
	}

	public static void launch(String[] args, String uso, String icone, String titulo, String unidade, double min,
			double max, double passo, double inicial, int y, ReadingFactory factory) {
		if (args.length != 3) {
			System.err.println("Invalid arguments! Uso: " + uso + " IP PORT Area");
			return;
		}
		final Areas area;
		final int porto;
		try {
			area = Areas.valueOf(args[2]);
			porto = Integer.parseInt(args[1]);
		} catch (IllegalArgumentException e) {
			System.err.println("Argumentos inválidos. Áreas possíveis: " + Arrays.toString(Areas.values()));
			return;
		}

		final ServerConnection sc;
		try {
			sc = new ServerConnection(args[0], porto);
			int id = sc.register(Type.SENSOR, area);
			System.out.println("Registado no servidor com o ID " + id);
		} catch (IOException e) {
			System.out.println("Não foi possível ligar ao servidor: " + e.getMessage());
			return;
		}

		JFrame janela = new JFrame(titulo + " em " + area + " - ID " + sc.getDeviceId());
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		JPanel painel = new JPanel(new BorderLayout());
		SensorControl control = new SensorControl(icone, titulo + " - " + area, unidade, min, max, passo, inicial,
				valor -> {
					SensorEvent event = factory.create(valor, area);
					try {
						sc.send(event);
						System.out.println("Enviado: " + event);
					} catch (IOException e) {
						System.out.println("Erro ao enviar ao servidor: " + e.getMessage());
					}
				});
		painel.add(control, BorderLayout.CENTER);
		janela.setContentPane(painel);
		janela.pack();
		janela.setLocation(100, y);
		janela.setVisible(true);
	}
}