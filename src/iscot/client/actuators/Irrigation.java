package iscot.client.actuators;

import java.util.Arrays;

import iscot.client.gui.ComponentState;
import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.events.orders.AreaIrrigationOrderEvent;

public class Irrigation extends Actuator {

	private final IrrigationIcon icon = new IrrigationIcon();

	public Irrigation(Areas area, String name) {
		super(area, name);
	}

	@Override
	protected ComponentState getIcon() {
		return icon;
	}

	@Override
	protected String getDeviceDescription() {
		return "Rega";
	}

	public void handleOrder(AreaIrrigationOrderEvent order) {
		if (!isForThisArea(order)) {
			return;
		}
		if (order.getState()) {
			icon.setAtiva(true);
			registerAction("Rega ligada");
		} else {
			icon.setAtiva(false);
			registerAction("Rega desligada");
		}
	}

	private void simulateLocalOrders() throws InterruptedException {
		boolean estado = true;
		for (int i = 0; i < 4; i++) {
			Thread.sleep(3000);
			handleOrder(new AreaIrrigationOrderEvent(estado, getArea()));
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

		Irrigation irrigation = new Irrigation(area, nome);
		irrigation.open(850, 400);

		irrigation.simulateLocalOrders();
		// TODO fase 5: receber e tratar as ordens enviadas pelo servidor
	}
}
