package iscot.client.actuators;

import iscot.client.gui.ACIcon;
import iscot.client.gui.ComponentState;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;
import iscot.events.orders.AreaTemperatureOrderEvent;
import iscot.events.orders.AreaVentilationOrderEvent;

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

	@Override
	protected String handleOrder(HighLevelOrderEvent order) {
		if (order instanceof AreaTemperatureOrderEvent) {
			AreaTemperatureOrderEvent ordem = (AreaTemperatureOrderEvent) order;
			try {
				if (ordem.getMode() == AirConditioningMode.Desligado) {
					icon.setModo(AirConditioningMode.Desligado);
					registerAction("Ar condicionado desligado");
				} else {
					icon.setTemperatura(ordem.getTemperature());
					icon.setModo(ordem.getMode());
					registerAction("Ar condicionado em modo " + ordem.getMode() + " a " + ordem.getTemperature() + " °C");
				}
			} catch (IllegalArgumentException e) {
				registerAction("Ordem inválida: " + e.getMessage());
				return ReceptionConfirmationMessage.NOK;
			}
		} else if (order instanceof AreaVentilationOrderEvent) {
			// Só ventila se não estiver a aquecer ou a arrefecer
			boolean ventilar = ((AreaVentilationOrderEvent) order).getState();
			AirConditioningMode atual = icon.getModo();
			if (ventilar && atual == AirConditioningMode.Desligado) {
				icon.setModo(AirConditioningMode.Ventilação);
				registerAction("Ar condicionado em modo Ventilação");
			} else if (!ventilar && atual == AirConditioningMode.Ventilação) {
				icon.setModo(AirConditioningMode.Desligado);
				registerAction("Ar condicionado desligado");
			}
		}
		return ReceptionConfirmationMessage.OK;
	}

	public static void main(String[] args) {
		launch(args, "AirConditioner", (area, nome) -> new AirConditioner(area, nome), 850, 100);
	}
}