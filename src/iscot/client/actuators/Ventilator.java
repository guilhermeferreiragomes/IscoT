package iscot.client.actuators;

import java.util.Arrays;

import iscot.client.gui.ComponentState;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.events.orders.AreaVentilationOrderEvent;

public class Ventilator extends Actuator {

	private final VentilatorIcon icon = new VentilatorIcon();

	public Ventilator(Areas area, String name) {
		super(area, name);
	}

	@Override
	protected ComponentState getIcon() {
		return icon;
	}

	@Override
	protected String getDeviceDescription() {
		return "Ventilador";
	}

	public void handleOrder(AreaVentilationOrderEvent order) {
		if (!isForThisArea(order)) {
			return;
		}
		if (order.getState()) {
			icon.setLigado(true);
			registerAction("Ventilador ligado");
		} else {
			icon.setLigado(false);
			registerAction("Ventilador desligado");
		}
	}

	private void simulateLocalOrders() throws InterruptedException {
		boolean estado = true;
		for (int i = 0; i < 4; i++) {
			Thread.sleep(3000);
			handleOrder(new AreaVentilationOrderEvent(estado, getArea()));
			estado = !estado;
		}
	}

	public static void main(String[] args) throws InterruptedException {
		if (args.length != 3 && args.length != 4) {
			System.err.println("Invalid arguments! Uso: IP PORT Area [Nome]");
			return;
		}
		Areas area;
		try {
			area = Areas.valueOf(args[2]);
		} catch (IllegalArgumentException e) {
			System.err.println("Área inválida: " + args[2] + ". Valores possíveis: " + Arrays.toString(Areas.values()));
			return;
		}
		String nome;
		if (args.length == 4) {
			nome = args[3];
		} else {
			nome = "";
		}

		// TODO fase 4: ligar ao servidor e registar com RegistrationEvent(Type.ACTUATOR, area)

		Ventilator ventilator = new Ventilator(area, nome);
		ventilator.open(500, 400);

		ventilator.simulateLocalOrders();
		// TODO fase 5: receber e tratar as ordens enviadas pelo servidor
	}
}
