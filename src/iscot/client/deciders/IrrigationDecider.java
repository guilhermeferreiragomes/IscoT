package iscot.client.deciders;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.orders.AreaIrrigationOrderEvent;
import iscot.events.sensors.GroundMoistureSensorEvent;
import iscot.events.sensors.RainSensorEvent;

// Rega quando a terra está seca (abaixo de 30%) e pára quando atinge 60%
// Se estiver a chover, não rega
public class IrrigationDecider extends Decider {

	public static final double SECO = 30;
	public static final double HUMIDO = 60;

	private Boolean ultimoEstado = null;
	private boolean aChover = false;

	public IrrigationDecider(Areas area) {
		super(area);
	}

	@Override
	protected String getDescription() {
		return "Decisor de rega";
	}

	@Override
	protected HighLevelOrderEvent decide(SensorEvent leitura) {
		Boolean regar = null;
		if (leitura instanceof RainSensorEvent) {
			aChover = ((RainSensorEvent) leitura).isRaining();
			if (aChover)
				regar = false;
		} else if (leitura instanceof GroundMoistureSensorEvent) {
			double m = ((GroundMoistureSensorEvent) leitura).getMoisture();
			if (m < SECO && !aChover)
				regar = true;
			else if (m >= HUMIDO)
				regar = false;
		}
		if (regar == null || regar.equals(ultimoEstado))
			return null;
		ultimoEstado = regar;
		return new AreaIrrigationOrderEvent(regar, getArea());
	}

	public static void main(String[] args) {
		launch(args, "IrrigationDecider", area -> new IrrigationDecider(area));
	}
}