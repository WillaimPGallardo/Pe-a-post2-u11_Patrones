package com.udes.envio.strategy;

import com.udes.envio.model.Pedido;
import org.springframework.stereotype.Component;

/**
 * Estrategia de envio estandar.
 * Gratis si el pedido supera $50, de lo contrario cuesta $5.99.
 */
@Component("ESTANDAR")
public class EnvioEstandar implements EstrategiaEnvio {

    private static final double UMBRAL_ENVIO_GRATIS = 50.0;
    private static final double COSTO_ESTANDAR = 5.99;

    @Override
    public double calcularCosto(Pedido pedido) {
        return pedido.getTotal() > UMBRAL_ENVIO_GRATIS ? 0.0 : COSTO_ESTANDAR;
    }
}
