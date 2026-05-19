package com.udes.envio;

import com.udes.envio.model.Cliente;
import com.udes.envio.model.Pedido;
import com.udes.envio.service.EnvioService;
import com.udes.envio.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite de pruebas para EnvioService.
 *
 * Cubre todos los casos de calcularEnvio() y aprobarCredito()
 * asegurando cobertura >= 80% exigida por el Quality Gate.
 *
 * Estas pruebas fueron escritas ANTES de refactorizar (Paso 2)
 * y siguen pasando sin modificaciones despues (Paso 4 y 5).
 */
@SpringBootTest
class EnvioServiceTest {

    @Autowired
    private EnvioService service;

    // =========================================================
    // Paso 2 — Pruebas base escritas ANTES de refactorizar
    // Estas pruebas NO se modifican despues de la refactorizacion
    // =========================================================

    @Test
    @DisplayName("[Paso 2] calcularEnvio ESTANDAR con total alto debe ser gratis")
    void calcularEnvio_estandar_conTotalAlto_debeSerGratis() {
        Pedido p = new Pedido();
        p.setTotal(60.0);
        assertEquals(0.0, service.calcularEnvio(p, "ESTANDAR"), 0.001);
    }

    @Test
    @DisplayName("[Paso 2] aprobarCredito con cliente nulo debe rechazar")
    void aprobarCredito_clienteNulo_debeRechazar() {
        assertEquals("RECHAZADO", service.aprobarCredito(null, 1000));
    }

    // =========================================================
    // Pruebas adicionales — calcularEnvio (cobertura completa)
    // =========================================================

    @Nested
    @DisplayName("calcularEnvio — todos los tipos")
    class CalcularEnvioTests {

        private Pedido pedidoBajo;
        private Pedido pedidoAlto;

        @BeforeEach
        void setUp() {
            pedidoBajo = new Pedido(30.0, "Pedido pequeño");
            pedidoAlto = new Pedido(60.0, "Pedido grande");
        }

        @Test
        @DisplayName("ESTANDAR con total <= 50 debe cobrar 5.99")
        void estandar_totalBajo_debeCobrar599() {
            assertEquals(5.99, service.calcularEnvio(pedidoBajo, "ESTANDAR"), 0.001);
        }

        @Test
        @DisplayName("ESTANDAR con total > 50 debe ser gratis")
        void estandar_totalAlto_debeSerGratis() {
            assertEquals(0.0, service.calcularEnvio(pedidoAlto, "ESTANDAR"), 0.001);
        }

        @Test
        @DisplayName("EXPRESS siempre debe costar 12.99")
        void express_debeCostars1299() {
            assertEquals(12.99, service.calcularEnvio(pedidoBajo, "EXPRESS"), 0.001);
        }

        @Test
        @DisplayName("MISMO_DIA debe costar 24.99")
        void mismoDia_debeCostars2499() {
            assertEquals(24.99, service.calcularEnvio(pedidoBajo, "MISMO_DIA"), 0.001);
        }

        @Test
        @DisplayName("GRATIS siempre debe costar 0")
        void gratis_debeSerCero() {
            assertEquals(0.0, service.calcularEnvio(pedidoBajo, "GRATIS"), 0.001);
        }

        @Test
        @DisplayName("Tipo desconocido debe lanzar IllegalArgumentException")
        void tipoDesconocido_debeLanzarExcepcion() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.calcularEnvio(pedidoBajo, "INVALIDO"));
        }

        @Test
        @DisplayName("Total exactamente en el umbral (50.0) debe cobrar 5.99")
        void estandar_totalExactoUmbral_debeCobrar599() {
            Pedido pedidoUmbral = new Pedido(50.0, "Justo en el limite");
            assertEquals(5.99, service.calcularEnvio(pedidoUmbral, "ESTANDAR"), 0.001);
        }
    }

    // =========================================================
    // Pruebas adicionales — aprobarCredito (Guard Clauses)
    // =========================================================

    @Nested
    @DisplayName("aprobarCredito — todos los guard clauses")
    class AprobarCreditoTests {

        private Cliente clienteValido;

        @BeforeEach
        void setUp() {
            clienteValido = new Cliente("Ana Lopez", true, 700, 5000.0);
        }

        @Test
        @DisplayName("Cliente valido con monto dentro del limite debe aprobar")
        void clienteValido_montoPermitido_debeAprobar() {
            assertEquals("APROBADO", service.aprobarCredito(clienteValido, 1000));
        }

        @Test
        @DisplayName("Cliente nulo debe rechazar (guard 1)")
        void clienteNulo_debeRechazar() {
            assertEquals("RECHAZADO", service.aprobarCredito(null, 1000));
        }

        @Test
        @DisplayName("Cliente inactivo debe rechazar (guard 2)")
        void clienteInactivo_debeRechazar() {
            clienteValido.setActivo(false);
            assertEquals("RECHAZADO", service.aprobarCredito(clienteValido, 1000));
        }

        @Test
        @DisplayName("Score menor a 600 debe rechazar (guard 3)")
        void scoreBajo_debeRechazar() {
            clienteValido.setScore(599);
            assertEquals("RECHAZADO", service.aprobarCredito(clienteValido, 1000));
        }

        @Test
        @DisplayName("Score exactamente 600 debe aprobar")
        void scoreExacto600_debeAprobar() {
            clienteValido.setScore(600);
            assertEquals("APROBADO", service.aprobarCredito(clienteValido, 1000));
        }

        @Test
        @DisplayName("Monto cero debe rechazar (guard 4)")
        void montoCero_debeRechazar() {
            assertEquals("RECHAZADO", service.aprobarCredito(clienteValido, 0));
        }

        @Test
        @DisplayName("Monto negativo debe rechazar (guard 4)")
        void montoNegativo_debeRechazar() {
            assertEquals("RECHAZADO", service.aprobarCredito(clienteValido, -100));
        }

        @Test
        @DisplayName("Monto superior al limite debe rechazar (guard 5)")
        void montoSuperaLimite_debeRechazar() {
            assertEquals("RECHAZADO", service.aprobarCredito(clienteValido, 6000));
        }

        @Test
        @DisplayName("Monto exactamente igual al limite debe aprobar")
        void montoIgualLimite_debeAprobar() {
            assertEquals("APROBADO", service.aprobarCredito(clienteValido, 5000.0));
        }
    }

    // =========================================================
    // Pruebas unitarias de las estrategias individualmente
    // =========================================================

    @Nested
    @DisplayName("Estrategias de envio — pruebas unitarias directas")
    class EstrategiasUnitTests {

        @Test
        @DisplayName("EnvioEstandar: total > 50 retorna 0")
        void envioEstandar_totalAlto_retornaCero() {
            EnvioEstandar estrategia = new EnvioEstandar();
            Pedido p = new Pedido(100.0, "test");
            assertEquals(0.0, estrategia.calcularCosto(p), 0.001);
        }

        @Test
        @DisplayName("EnvioEstandar: total <= 50 retorna 5.99")
        void envioEstandar_totalBajo_retorna599() {
            EnvioEstandar estrategia = new EnvioEstandar();
            Pedido p = new Pedido(20.0, "test");
            assertEquals(5.99, estrategia.calcularCosto(p), 0.001);
        }

        @Test
        @DisplayName("EnvioExpress siempre retorna 12.99")
        void envioExpress_siempreRetorna1299() {
            EnvioExpress estrategia = new EnvioExpress();
            Pedido p = new Pedido(0.0, "test");
            assertEquals(12.99, estrategia.calcularCosto(p), 0.001);
        }

        @Test
        @DisplayName("EnvioMismoDia siempre retorna 24.99")
        void envioMismoDia_siempreRetorna2499() {
            EnvioMismoDia estrategia = new EnvioMismoDia();
            Pedido p = new Pedido(0.0, "test");
            assertEquals(24.99, estrategia.calcularCosto(p), 0.001);
        }

        @Test
        @DisplayName("EnvioGratis siempre retorna 0")
        void envioGratis_siempreRetornaCero() {
            EnvioGratis estrategia = new EnvioGratis();
            Pedido p = new Pedido(999.0, "test");
            assertEquals(0.0, estrategia.calcularCosto(p), 0.001);
        }
    }
}
