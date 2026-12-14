package iscot.client.actuators;

import iscot.client.gui.ComponentState;
import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;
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

	@Override
	protected String handleOrder(HighLevelOrderEvent order) {
		if (order instanceof AreaLightingOrderEvent) {
			boolean ligar = ((AreaLightingOrderEvent) order).getState();
			icon.setLigada(ligar);
			registerAction(ligar ? "Lâmpada ligada" : "Lâmpada desligada");
		}
		return ReceptionConfirmationMessage.OK;
	}

	public static void main(String[] args) {
		launch(args, "Light", (area, nome) -> new Light(area, nome), 500, 100);
	}
}