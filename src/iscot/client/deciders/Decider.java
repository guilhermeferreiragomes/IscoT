package iscot.client.deciders;

import java.io.IOException;
import java.util.Arrays;

import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;
import iscot.events.SensorEvent;

// recebe as leituras da sua área, decide e publica ordens
public abstract class Decider {

	private final Areas area;

	protected Decider(Areas area) {
		this.area = area;
	}

	public Areas getArea() {
		return area;
	}

	protected abstract String getDescription();

	protected abstract HighLevelOrderEvent decide(SensorEvent leitura);

	public void run(String ip, int porto) throws IOException {
		ServerConnection connection = new ServerConnection(ip, porto);
		int id = connection.register(Type.DECIDER, area);
		System.out.println(getDescription() + " registado no servidor com o ID " + id);
		while (true) {
			Event event = connection.receive();
			if (event instanceof SensorEvent && event.getArea() == area) {
				HighLevelOrderEvent ordem = decide((SensorEvent) event);
				if (ordem != null) {
					connection.send(ordem);
					System.out.println("Ordem publicada: " + ordem);
				}
			}
			connection.confirm(event, ReceptionConfirmationMessage.OK);
		}
	}

	protected static void launch(String[] args, String uso, DeciderFactory factory) {
		if (args.length != 3) {
			System.err.println("Invalid arguments! Uso: " + uso + " IP PORT Area");
			return;
		}
		try {
			Areas area = Areas.valueOf(args[2]);
			int porto = Integer.parseInt(args[1]);
			factory.create(area).run(args[0], porto);
		} catch (IllegalArgumentException e) {
			System.err.println("Argumentos inválidos. Áreas possíveis: " + Arrays.toString(Areas.values()));
		} catch (IOException e) {
			System.out.println("Ligação ao servidor terminada: " + e.getMessage());
		}
	}

	protected interface DeciderFactory {
		Decider create(Areas area);
	}
}