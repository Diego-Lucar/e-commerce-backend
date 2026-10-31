package com.imilla.ecommerce.ecommerce_backend.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Tarea programada que expira los pedidos pendientes que superaron las 48
 * horas sin ser gestionados.
 *
 * <p>
 * No borra pedidos: los marca como {@code EXPIRADO} y libera sus reservas de
 * stock para que vuelvan a estar disponibles.
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderExpirationJob {

    private final OrderService orderService;

    /**
     * Ejecuta la expiracion de pedidos cada hora, en el minuto 0.
     */
    @Scheduled(cron = "0 0 * * * *")
    public void expireOverdueOrders() {
        int expired = orderService.expireOverdueOrders();
        if (expired > 0) {
            log.info("Se expiraron {} pedidos pendientes que superaron las {} horas",
                    expired, 6);
        }
    }
}
