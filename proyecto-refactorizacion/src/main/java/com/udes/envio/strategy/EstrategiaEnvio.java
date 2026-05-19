package com.udes.envio.strategy;

import com.udes.envio.model.Pedido;

/**
 * Interfaz que define el contrato para calcular el costo de envio.
 *
 * Implementa el patron Strategy, permitiendo agregar nuevos tipos de envio
 * sin modificar el servicio (principio Open/Closed).
 */
public interface EstrategiaEnvio {

    /**
     * Calcula el costo de envio para el pedido dado.
     *
     * @param pedido el pedido para el cual calcular el costo
     * @return costo del envio en dolares
     */
    double calcularCosto(Pedido pedido);
}
