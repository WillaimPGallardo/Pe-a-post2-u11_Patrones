package com.udes.envio.strategy;

import com.udes.envio.model.Pedido;
import org.springframework.stereotype.Component;

/**
 * Estrategia de envio express.
 * Tarifa fija de $12.99 independientemente del total del pedido.
 */
@Component("EXPRESS")
public class EnvioExpress implements EstrategiaEnvio {

    private static final double COSTO_EXPRESS = 12.99;

    @Override
    public double calcularCosto(Pedido pedido) {
        return COSTO_EXPRESS;
    }
}
