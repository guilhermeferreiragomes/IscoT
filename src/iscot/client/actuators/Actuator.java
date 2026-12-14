package iscot.client.actuators;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.Arrays;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.ServerConnection;
import iscot.client.gui.ActionHistory;
import iscot.client.gui.ComponentState;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;

public abstract class Actuator {

	private final Areas area;
	private final String name;
	private final ActionHistory history = new ActionHistory();
	private ServerConnection connection;

	protected Actuator(Areas area, String name) {
		this.area = area;
		this.name = name;
	}

	public Areas getArea() {
		return area;
	}

	public String getName() {
		return name;
	}

	protected abstract ComponentState getIcon();

	protected abstract String getDeviceDescription();

	// Devolve OK (executada ou não aplicável a este dispositivo) ou NOK (ordem inválida)
	protected abstract String handleOrder(HighLevelOrderEvent order);

	protected boolean isForThisArea(HighLevelOrderEvent order) {
		return order.getArea() == area;
	}

	protected void registerAction(String action) {
		history.addAction(action);
	}

	// Liga ao servidor, regista-se e arranca a thread que recebe as ordens
	public void connect(String ip, int porto) throws IOException {
		connection = new ServerConnection(ip, porto);
		int id = connection.register(Type.ACTUATOR, area);
		System.out.println(getDeviceDescription() + " registado no servidor com o ID " + id);
		new Thread(() -> receiveOrders()).start();
	}


	private void receiveOrders() {
		try {
			while (true) {
				Event event = connection.receive();
				String status = ReceptionConfirmationMessage.OK;
				if (event instanceof HighLevelOrderEvent && isForThisArea((HighLevelOrderEvent) event)) {
					status = handleOrder((HighLevelOrderEvent) event);
				}
				connection.confirm(event, status);
			}
		} catch (IOException e) {
			registerAction("Ligação ao servidor perdida");
		}
	}

	public void open(int x, int y) {
		String titulo = getDeviceDescription() + (name.isEmpty() ? "" : " (" + name + ")") + " em " + area
				+ (connection == null ? "" : " - ID " + connection.getDeviceId());
		JFrame janela = new JFrame(titulo);
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel painel = new JPanel(new BorderLayout());
		painel.add(getIcon(), BorderLayout.CENTER);
		painel.add(history, BorderLayout.SOUTH);
		janela.setContentPane(painel);
		janela.pack();
		janela.setLocation(x, y);
		janela.setVisible(true);
	}

	protected static void launch(String[] args, String uso, ActuatorFactory factory, int x, int y) {
		if (args.length != 3 && args.length != 4) {
			System.err.println("Invalid arguments! Uso: " + uso + " IP PORT Area [Nome]");
			return;
		}
		Areas area;
		int porto;
		try {
			area = Areas.valueOf(args[2]);
			porto = Integer.parseInt(args[1]);
		} catch (IllegalArgumentException e) {
			System.err.println("Argumentos inválidos. Áreas possíveis: " + Arrays.toString(Areas.values()));
			return;
		}
		String nome = args.length == 4 ? args[3] : "";
		Actuator actuator = factory.create(area, nome);
		try {
			actuator.connect(args[0], porto);
		} catch (IOException e) {
			System.out.println("Não foi possível ligar ao servidor: " + e.getMessage());
			return;
		}
		actuator.open(x, y);
	}

	protected interface ActuatorFactory {
		Actuator create(Areas area, String name);
	}
}