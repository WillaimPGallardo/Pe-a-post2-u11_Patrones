package com.udes.envio.strategy;

import com.udes.envio.model.Pedido;
import org.springframework.stereotype.Component;

/**
 * Estrategia de envio en el mismo dia.
 * Tarifa premium fija de $24.99.
 */
@Component("MISMO_DIA")
public class EnvioMismoDia implements EstrategiaEnvio {

    private static final double COSTO_MISMO_DIA = 24.99;

    @Override
    public double calcularCosto(Pedido pedido) {
        return COSTO_MISMO_DIA;
    }
}
