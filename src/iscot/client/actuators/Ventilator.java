package iscot.client.actuators;

import iscot.client.gui.ComponentState;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;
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

	@Override
	protected String handleOrder(HighLevelOrderEvent order) {
		if (order instanceof AreaVentilationOrderEvent) {
			boolean ligar = ((AreaVentilationOrderEvent) order).getState();
			icon.setLigado(ligar);
			registerAction(ligar ? "Ventilador ligado" : "Ventilador desligado");
		}
		return ReceptionConfirmationMessage.OK;
	}

	public static void main(String[] args) {
		launch(args, "Ventilator", (area, nome) -> new Ventilator(area, nome), 500, 400);
	}
}