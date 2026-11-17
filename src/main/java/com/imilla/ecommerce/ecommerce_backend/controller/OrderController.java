package com.imilla.ecommerce.ecommerce_backend.controller;

import com.imilla.ecommerce.ecommerce_backend.dto.request.OrderCreateRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.request.OrderPreviewRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderPreviewResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.User;
import com.imilla.ecommerce.ecommerce_backend.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    /**
     * Crea un pedido para el usuario autenticado.
     *
     * <p>
     * Requiere el header {@code Authorization: Bearer} con un token valido.
     * El email se toma del contexto de seguridad (filtro JWT), nunca del
     * cuerpo de la peticion; el total, los snapshots y la reserva de stock
     * los calcula el servicio.
     * </p>
     *
     * @param user    usuario autenticado extraido del contexto de seguridad
     * @param request direccion de entrega e items del pedido
     * @return el pedido creado con su numero, estado {@code PENDIENTE},
     * URL de WhatsApp e items, con estado 201
     */
    @PostMapping
    public ResponseEntity<OrderResponseDTO> create(@AuthenticationPrincipal User user,
                                                   @Valid @RequestBody OrderCreateRequestDTO request) {
        OrderResponseDTO response = orderService.createOrder(user.getEmail(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response); // 201
    }

    @PostMapping("/preview")
    public ResponseEntity<OrderPreviewResponseDTO> preview(@Valid @RequestBody OrderPreviewRequestDTO request){
        return ResponseEntity.ok(orderService.previewOrder(request.orderItems()));
    }

    /**
     * Devuelve los pedidos del usuario autenticado, del mas reciente al mas
     * antiguo.
     *
     * <p>
     * El servicio valida que el email exista y solo devuelve pedidos del
     * titular; no hay forma de consultar los de otro usuario.
     * </p>
     *
     * @param user usuario autenticado extraido del contexto de seguridad
     * @return lista de pedidos del usuario con estado 200
     */
    @GetMapping("/my")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(orderService.getMyOrders(user.getEmail()));
    }

    /**
     * Devuelve un pedido del usuario autenticado validando que le pertenezca.
     *
     * <p>
     * Si el pedido no existe o pertenece a otro usuario la respuesta es la
     * misma: 404, para no revelar la existencia de pedidos ajenos.
     * </p>
     *
     * @param user    usuario autenticado extraido del contexto de seguridad
     * @param orderId identificador del pedido
     * @return pedido encontrado con estado 200, o 404 si no existe o no es suyo
     */
    @GetMapping("/my/{orderId}")
    public ResponseEntity<OrderResponseDTO> getMyOrderById(@AuthenticationPrincipal User user,
                                                           @PathVariable Integer orderId) {
        return ResponseEntity.ok(orderService.getMyOrderById(user.getEmail(), orderId));
    }
}
