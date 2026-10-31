package com.imilla.ecommerce.ecommerce_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.imilla.ecommerce.ecommerce_backend.dto.request.OrderStatusUpdateRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.OrderStatus;
import com.imilla.ecommerce.ecommerce_backend.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints de administracion de pedidos.
 *
 * <p>
 * Protegidos con {@code hasRole("ADMIN")} en {@code SecurityConfig}. Permite
 * listar pedidos por estado, ver el detalle y su historial, y cambiar el
 * estado (lo que aplica los efectos de stock y reserva).
 * </p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * Lista los pedidos en los estados indicados.
     *
     * <p>
     * Sin parametros devuelve los pedidos activos ({@code PENDIENTE} y
     * {@code EN_PREPARACION}), que son los que el panel debe gestionar. Se
     * aceptan varios estados separados por coma, por ejemplo
     * {@code ?status=TERMINADO,EXPIRADO}.
     * </p>
     *
     * @param status estados a filtrar; opcional
     * @return pedidos en esos estados, del mas reciente al mas antiguo, con 200
     */
    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAll(
            @RequestParam(required = false) List<OrderStatus> status) {
        List<OrderStatus> statuses = (status == null || status.isEmpty())
                ? List.of(OrderStatus.PENDIENTE, OrderStatus.EN_PREPARACION)
                : status;
        return ResponseEntity.ok(orderService.getAllByStatus(statuses));
    }

    /**
     * Devuelve el detalle de un pedido sin validar propietario.
     *
     * @param orderId identificador del pedido
     * @return pedido encontrado con 200, o 404 si no existe
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getById(@PathVariable Integer orderId) {
        return ResponseEntity.ok(orderService.getById(orderId));
    }

    /**
     * Cambia el estado de un pedido aplicando las reglas de stock.
     *
     * <p>
     * El service valida la transicion: por ejemplo {@code PENDIENTE ->
     * TERMINADO} directo se rechaza con 400. Al pasar a {@code EN_PREPARACION}
     * se descuenta el stock real; al cancelar se restaura o libera la reserva
     * segun el estado de origen.
     * </p>
     *
     * @param orderId identificador del pedido
     * @param request estado destino
     * @return pedido actualizado con 200, o 400 si la transicion no esta permitida
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateStatus(@PathVariable Integer orderId,
            @Valid @RequestBody OrderStatusUpdateRequestDTO request) {
        return ResponseEntity.ok(orderService.changeStatus(orderId, request.status()));
    }

}
