package com.udes.envio.strategy;

import com.udes.envio.model.Pedido;
import org.springframework.stereotype.Component;

/**
 * Estrategia de envio gratuito.
 * Siempre retorna costo cero (promociones, cupones, etc.).
 */
@Component("GRATIS")
public class EnvioGratis implements EstrategiaEnvio {

    @Override
    public double calcularCosto(Pedido pedido) {
        return 0.0;
    }
}
