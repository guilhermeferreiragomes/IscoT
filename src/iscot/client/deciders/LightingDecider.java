package iscot.client.deciders;

import iscot.enums.Areas;
import iscot.events.orders.AreaLightingOrderEvent;
import iscot.events.sensors.LightSensorEvent;

public class LightingDecider {

	private final Areas area;
	private final double limiar;
	private Boolean ultimoEstado = null;

	public LightingDecider(Areas area, double limiar) {
		this.area = area;
		this.limiar = limiar;
	}

	public AreaLightingOrderEvent decide(LightSensorEvent leitura) {
		if (leitura.getArea() != area) {
			return null;
		}
		boolean ligar = leitura.getLight() < limiar;
		if (ultimoEstado != null && ultimoEstado == ligar) {
			return null;
		}
		ultimoEstado = ligar;
		return new AreaLightingOrderEvent(ligar, area);
	}
}
