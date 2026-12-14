package iscot.client.actuators;

import iscot.client.gui.ComponentState;
import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;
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

	@Override
	protected String handleOrder(HighLevelOrderEvent order) {
		if (order instanceof AreaIrrigationOrderEvent) {
			boolean ligar = ((AreaIrrigationOrderEvent) order).getState();
			icon.setAtiva(ligar);
			registerAction(ligar ? "Rega ligada" : "Rega desligada");
		}
		return ReceptionConfirmationMessage.OK;
	}

	public static void main(String[] args) {
		launch(args, "Irrigation", (area, nome) -> new Irrigation(area, nome), 850, 400);
	}
}