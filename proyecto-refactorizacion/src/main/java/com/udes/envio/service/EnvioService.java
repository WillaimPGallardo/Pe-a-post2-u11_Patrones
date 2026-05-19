package com.udes.envio.service;

import com.udes.envio.model.Cliente;
import com.udes.envio.model.Pedido;
import com.udes.envio.strategy.EstrategiaEnvio;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * Servicio principal de envios y credito.
 *
 * <p>Aplica dos tecnicas de refactorizacion:
 * <ul>
 *   <li><b>Replace Conditional with Polymorphism</b>: el calculo de envio
 *       se delega a implementaciones de {@link EstrategiaEnvio}, eliminando
 *       el switch original (CC=5 → CC=1).</li>
 *   <li><b>Guard Clauses</b>: la aprobacion de credito usa retornos
 *       anticipados en lugar de arrow code anidado (CC=6 → CC=2).</li>
 * </ul>
 */
@Service
public class EnvioService {

    private final Map<String, EstrategiaEnvio> estrategias;

    /**
     * Inyeccion por constructor de todas las estrategias registradas en Spring.
     * Spring inyecta automaticamente un Map<String, EstrategiaEnvio> donde
     * la clave es el nombre del @Component de cada implementacion.
     *
     * @param estrategias mapa de nombre → implementacion de estrategia
     */
    public EnvioService(Map<String, EstrategiaEnvio> estrategias) {
        this.estrategias = estrategias;
    }

    /**
     * Calcula el costo de envio delegando a la estrategia correspondiente.
     *
     * <p>CC refactorizada = 1 (sin ramas condicionales en este metodo).
     * La logica esta distribuida en cada implementacion de EstrategiaEnvio.
     *
     * @param pedido   el pedido a enviar
     * @param tipoEnvio tipo de envio (ESTANDAR, EXPRESS, MISMO_DIA, GRATIS)
     * @return costo del envio
     * @throws IllegalArgumentException si el tipo de envio no existe
     */
    public double calcularEnvio(Pedido pedido, String tipoEnvio) {
        return Optional.ofNullable(estrategias.get(tipoEnvio))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tipo de envio desconocido: " + tipoEnvio))
                .calcularCosto(pedido);
    }

    /**
     * Aprueba o rechaza una solicitud de credito usando Guard Clauses.
     *
     * <p>CC refactorizada = 2 (una rama: el happy path vs. los guards).
     * Cada guard retorna "RECHAZADO" anticipadamente si no se cumple
     * la condicion, eliminando el anidamiento original de 5 niveles.
     *
     * @param cliente cliente que solicita el credito
     * @param monto   monto solicitado
     * @return "APROBADO" o "RECHAZADO"
     */
    public String aprobarCredito(Cliente cliente, double monto) {
        if (cliente == null)                        return "RECHAZADO";
        if (!cliente.isActivo())                    return "RECHAZADO";
        if (cliente.getScore() < 600)               return "RECHAZADO";
        if (monto <= 0)                             return "RECHAZADO";
        if (monto > cliente.getLimiteCredito())     return "RECHAZADO";
        return "APROBADO";
    }
}
