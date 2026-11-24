package iscot.client.actuators;

import java.util.Arrays;

import iscot.client.gui.ComponentState;
import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.events.orders.AreaLightingOrderEvent;

public class Light extends Actuator {

	private final LightIcon icon = new LightIcon();

	public Light(Areas area, String name) {
		super(area, name);
	}

	@Override
	protected ComponentState getIcon() {
		return icon;
	}

	@Override
	protected String getDeviceDescription() {
		return "Luz";
	}

	public void handleOrder(AreaLightingOrderEvent order) {
		if (!isForThisArea(order)) {
			return;
		}
		if (order.getState()) {
			icon.setLigada(true);
			registerAction("Lâmpada ligada");
		} else {
			icon.setLigada(false);
			registerAction("Lâmpada desligada");
		}
	}

	private void simulateLocalOrders() throws InterruptedException {
		boolean estado = true;
		for (int i = 0; i < 4; i++) {
			Thread.sleep(3000);
			handleOrder(new AreaLightingOrderEvent(estado, getArea()));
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

		Light light = new Light(area, nome);
		light.open(500, 100);

		light.simulateLocalOrders();
		// TODO fase 5: receber e tratar as ordens enviadas pelo servidor
	}
}
