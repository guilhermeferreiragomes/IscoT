package iscot.client.actuators;

import java.util.Arrays;

import iscot.client.gui.ACIcon;
import iscot.client.gui.ComponentState;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.events.orders.AreaTemperatureOrderEvent;

public class AirConditioner extends Actuator {

	private final ACIcon icon = new ACIcon();

	public AirConditioner(Areas area, String name) {
		super(area, name);
	}

	@Override
	protected ComponentState getIcon() {
		return icon;
	}

	@Override
	protected String getDeviceDescription() {
		return "Ar condicionado";
	}

	public void handleOrder(AreaTemperatureOrderEvent order) {
		if (!isForThisArea(order)) {
			return;
		}
		if (order.getMode() == AirConditioningMode.Desligado) {
			icon.setModo(AirConditioningMode.Desligado);
			registerAction("Ar condicionado desligado");
		} else {
			icon.setTemperatura(order.getTemperature());
			icon.setModo(order.getMode());
			registerAction("Ar condicionado em modo " + order.getMode() + " a " + order.getTemperature() + " °C");
		}
	}

	private void simulateLocalOrders() throws InterruptedException {
		AreaTemperatureOrderEvent[] ordens = {
				new AreaTemperatureOrderEvent(AirConditioningMode.Frio, 22, getArea()),
				new AreaTemperatureOrderEvent(AirConditioningMode.Desligado, -1, getArea()),
				new AreaTemperatureOrderEvent(AirConditioningMode.Aquecimento, 25, getArea()),
				new AreaTemperatureOrderEvent(AirConditioningMode.Ventilação, 24, getArea()),
				new AreaTemperatureOrderEvent(AirConditioningMode.Desligado, -1, getArea()) };
		for (AreaTemperatureOrderEvent ordem : ordens) {
			Thread.sleep(3000);
			handleOrder(ordem);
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

		AirConditioner airConditioner = new AirConditioner(area, nome);
		airConditioner.open(850, 100);

		airConditioner.simulateLocalOrders();
		// TODO fase 5: receber e tratar as ordens enviadas pelo servidor
	}
}
