package com.imilla.ecommerce.ecommerce_backend.service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderPreviewResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.entity.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imilla.ecommerce.ecommerce_backend.dto.request.OrderCreateRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.request.OrderItemRequestDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderItemResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderResponseDTO.CustomerInfo;
import com.imilla.ecommerce.ecommerce_backend.dto.response.OrderResponseDTO.DeliveryInfo;
import com.imilla.ecommerce.ecommerce_backend.exception.ResourceNotFoundException;
import com.imilla.ecommerce.ecommerce_backend.repository.AddressRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.OrderRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.ProductVariantRepository;
import com.imilla.ecommerce.ecommerce_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para gestionar los pedidos del e-commerce.
 *
 * <p>
 * Los pedidos nacen en estado {@code PENDIENTE} con el stock reservado pero
 * sin descontar; el stock real se descuenta recien cuando el administrador
 * pasa el pedido a {@code EN_PREPARACION}. Los pedidos pendientes no
 * gestionados expiran a las 6 horas.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;


    /**
     * Transiciones permitidas para los cambios de estado.
     * PENDIENTE -> EN_PREPARACION | CANCELADO | EXPIRADO
     * EN_PREPARACION -> TERMINADO | CANCELADO
     */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSICIONES_PERMITIDAS = Map.of(
            OrderStatus.PENDIENTE, Set.of(OrderStatus.EN_PREPARACION, OrderStatus.CANCELADO, OrderStatus.EXPIRADO),
            OrderStatus.EN_PREPARACION, Set.of(OrderStatus.TERMINADO, OrderStatus.CANCELADO),
            OrderStatus.TERMINADO, Set.of(),
            OrderStatus.EXPIRADO, Set.of(),
            OrderStatus.CANCELADO, Set.of()
    );

    private static final int EXPIRACION_HORAS = 6;

    @Value("${whatsapp.number}")
    private String whatsappNumber;

    /**
     * Crea un pedido en estado {@code PENDIENTE} reservando el stock sin descontarlo.
     * <p>
     * El stock real no se modifica hasta que el administrador pase el pedido
     * a {@code EN_PREPARACION}.
     * </p>
     *
     * @param userEmail email del usuario autenticado tomado del token
     * @param request   dirección de entrega e items solicitados
     * @return pedido creado , url de WhatsApp y sus items
     * @throws ResourceNotFoundException si el usario, direccion o una variante no existe
     * @throws IllegalArgumentException  si la direccion no pertenece al usuario, el pedido esta vacio
     *                                   o no hay disponibilidad de stock
     */
    @Transactional
    public OrderResponseDTO createOrder(String userEmail, OrderCreateRequestDTO request) {
        var user = findUserByEmail(userEmail);
        var address = findAddressOrException(user, request.addressId());

        if (request.orderItems() == null || request.orderItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un item");
        }
        Order order = new Order();
        setAttributes(order, request, user, address);

        Order saved = orderRepository.save(order);
        return toOrderResponse(saved);
    }

    /**
     * Expira los pedidos PENDIENTE cuyo limite de 6 horas ya vencio,
     * liberando las reservas de stock.
     * <p>
     * Lo invoca {@code OrderExpirationJob} de forma programada.
     * </p>
     *
     * @return cantidad de pedidos expirados
     */
    @Transactional
    public int expireOverdueOrders() {
        var overdue = orderRepository.findByStatusAndExpiresAtBefore(OrderStatus.PENDIENTE, LocalDateTime.now());
        for (Order order : overdue) {
            applyStatusChange(order, OrderStatus.EXPIRADO);
        }
        return overdue.size();
    }

    /**
     * Cambia el estado de un pedido aplicando las reglas de stock
     * <p>
     * Al entra en estado {@code EN_PREPARACION} se consume la reserva y se descuenta
     * el stock real. Al cancelar un pedido ya en preparacion se restaura el stock.
     * </p>
     *
     * @param orderId   identificador del pedido
     * @param newStatus estado de destino
     * @return pedido actualizado
     * @throws ResourceNotFoundException si el pedido no existe
     * @throws IllegalArgumentException  si la transicion no está permitida o no hay
     *                                   stock sufuciente.
     */
    @Transactional
    public OrderResponseDTO changeStatus(Integer orderId, OrderStatus newStatus) {
        var order = findOrderOrException(orderId);
        applyStatusChange(order, newStatus);
        return toOrderResponse(order);
    }

    /**
     * Obtiene los pedidos del usuario autenticado, del mas reciente al mas antiguo.
     *
     * @param userEmail email del usuario autenticado
     * @return lista de pedidos del usuario
     * @throws ResourceNotFoundException si el usuario no existe
     */
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getMyOrders(String userEmail) {
        var user = findUserByEmail(userEmail);
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toOrderResponse).toList();
    }

    /**
     * Obtiene un pedido del usuario autenticado validando que le pertenezca
     *
     * @param userEmail email del usuario autenticado
     * @param orderId   identificador del pedido
     * @return pedido encontrado
     * @throws ResourceNotFoundException si el pedido no existe o no pertenece al usuario
     */
    @Transactional(readOnly = true)
    public OrderResponseDTO getMyOrderById(String userEmail, Integer orderId) {
        var user = findUserByEmail(userEmail);
        var order = orderRepository.findByIdAndUserId(orderId, user.getId()).orElseThrow(
                () -> new ResourceNotFoundException("Pedido con id: " + orderId + " no encontrado")
        );
        return toOrderResponse(order);
    }

    /**
     * Obtiene los pedidos que estan en los estados indicados, ordenando del mas
     * reciente al mas antiguo.
     *
     * @param status estados a filtrar
     * @return lista de pedidos en el estado indicado
     */
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllByStatus(List<OrderStatus> status) {
        return orderRepository.findByStatusInOrderByCreatedAtDesc(status).stream()
                .map(this::toOrderResponse).toList();
    }

    /**
     * Obtiene cualquier pedido por su identificador
     *
     * @param orderId identificador del pedido
     * @return pedido encontrado
     * @throws ResourceNotFoundException si el pedido no existe
     */
    @Transactional(readOnly = true)
    public OrderResponseDTO getById(Integer orderId) {
        return toOrderResponse(findOrderOrException(orderId));
    }

    @Transactional(readOnly = true)
    public OrderPreviewResponseDTO previewOrder(List<OrderItemRequestDTO> items) {
        Map<Integer, Integer> normalizado = normalizarItems(items);

        List<OrderPreviewResponseDTO.PreviewLineDTO> lineas = new ArrayList<>();
        List<String> mensajes = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        boolean valid = true;

        for (Map.Entry<Integer, Integer> entry : normalizado.entrySet()) {
            Integer variantId = entry.getKey();
            Integer quantity = entry.getValue();

            Optional<ProductVariant> opt = productVariantRepository.findById(variantId);
            if (opt.isEmpty()) {
                valid = false;
                String msg = "Producto con variante " + variantId + " ya no esta disponible";
                mensajes.add(msg);
                lineas.add(new OrderPreviewResponseDTO.PreviewLineDTO(
                        variantId,
                        "Producto no disponible",
                        "-", "-",
                        BigDecimal.ZERO,
                        quantity,
                        0,
                        BigDecimal.ZERO,
                        false,
                        msg
                ));
                continue;
            }

            ProductVariant variant = opt.get();
            int availableStock = variant.getAvailableStock();
            boolean available = quantity <= availableStock;
            BigDecimal unitPrice = variant.getProduct().getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

            if (!available) {
                valid = false;
                String msg = "Solo quedan " + availableStock + " unidades de "
                        + variant.getProduct().getName()
                        + " " + variant.getColor().getName()
                        + "/" + variant.getSize().getName();
                mensajes.add(msg);
                lineas.add(new OrderPreviewResponseDTO.PreviewLineDTO(
                        variantId,
                        variant.getProduct().getName(),
                        variant.getColor().getName(),
                        variant.getSize().getName(),
                        unitPrice,
                        quantity,
                        availableStock,
                        subtotal,
                        false,
                        msg
                ));
                continue;
            }

            lineas.add(new OrderPreviewResponseDTO.PreviewLineDTO(
                    variantId,
                    variant.getProduct().getName(),
                    variant.getColor().getName(),
                    variant.getSize().getName(),
                    unitPrice,
                    quantity,
                    availableStock,
                    subtotal,
                    true,
                    null
            ));
            total = total.add(subtotal);
        }
        return new OrderPreviewResponseDTO(valid, lineas, total, mensajes);
    }


    /**
     * Agrupa los items por variantId sumando cantidades
     * Mantiene el orden de primera aparición.
     *
     * @param items lista original (puede tener variantIds duplicados)
     * @return mapa LinkedHashMap: variantId → cantidad total
     */
    private Map<Integer, Integer> normalizarItems(List<OrderItemRequestDTO> items) {
        Map<Integer, Integer> agrupado = new LinkedHashMap<>();
        for (OrderItemRequestDTO item : items) {
            if (item.quantity() == null || item.quantity() <= 0) {
                throw new IllegalArgumentException("Cantidad invalida para la variante: " + item.variantId());
            }
            agrupado.merge(item.variantId(), item.quantity(), Integer::sum);
        }
        return agrupado;
    }


    /**
     * Aplica una transicion de estado
     *
     * @param order     pedido pora cambiar estado
     * @param newStatus estado al que va a cambiar
     * @throws IllegalArgumentException si la transicion no está permitida o no hay stock
     */
    private void applyStatusChange(Order order, OrderStatus newStatus) {
        OrderStatus previo = order.getStatus();
        assertValidTransition(previo, newStatus);
        applyStockEffect(order, previo, newStatus);
        order.setStatus(newStatus);
        if (newStatus == OrderStatus.TERMINADO) {
            order.setCompletedAt(LocalDateTime.now());
        }
    }

    /**
     * Valida que la transicion esté permitida en los cambios de estado
     *
     * @param from estado actual
     * @param to   estado destino
     * @throws IllegalArgumentException si la transición no está permitida
     */
    private void assertValidTransition(OrderStatus from, OrderStatus to) {
        if (to == null) {
            throw new IllegalArgumentException("El estado destino es requerido");
        }
        Set<OrderStatus> allowed = TRANSICIONES_PERMITIDAS.getOrDefault(from, Set.of());
        if (!allowed.contains(to)) {
            throw new IllegalArgumentException("Transición no permitida de: " + from + " a " + to);
        }
    }

    /**
     * Recalcular stock y reserva segun los estados del pedido
     * <p>
     * {@code PENDIENTE -> EN_PREPARACION} consume la reserva y descuenta stock real;
     * {@code PENDIENTE -> CANCELADO|EXPIRADO} solo libera la reserva;
     * {@code EN_PREPARACION -> CANCELADO} restaura el stock real;
     * </p>
     *
     * @param order pedido afectado
     * @param from  estado inicial
     * @param to    nuevo estado
     */
    private void applyStockEffect(Order order, OrderStatus from, OrderStatus to) {
        //Recorrer todos los productos del pedido
        for (OrderItem item : order.getItems()) {
            //Obtener variante y cantidad solicitada
            ProductVariant variant = item.getVariant();
            int quantity = item.getQuantity();
            if (quantity <= 0) {
                throw new IllegalArgumentException("Cantidad invalida en el pedido para la variante " + variant.getId());
            }
            //Cuando el pedido va de PENDIENTE a EN_PREPARACION
            if (from == OrderStatus.PENDIENTE && to == OrderStatus.EN_PREPARACION) {
                //comprobar que el stock real sea suficiente
                if (variant.getStock() < quantity) {
                    throw new IllegalArgumentException("No hay stock suficiente");
                }
                if (variant.getReservedStock() < quantity) {
                    throw new IllegalStateException(
                            "Reserva inconsistente para la variante " + variant.getId()
                                    + ": reservedStock=" + variant.getReservedStock()
                                    + ", quantity=" + quantity
                    );
                }
                //reduce la reserva y el stock real
                variant.setReservedStock(variant.getReservedStock() - quantity);
                variant.setStock(variant.getStock() - quantity);
            } else if (from == OrderStatus.PENDIENTE) {
                if (variant.getReservedStock() < quantity) {
                    throw new IllegalStateException(
                            "Reserva inconsistente al liberar para la variante " + variant.getId()
                                    + ": reservedStock=" + variant.getReservedStock()
                                    + ", quantity=" + quantity);
                }
                //CANCELADO O EXPIRADO: solo se libera la reserva, el stock real nunca se tocó
                variant.setReservedStock(variant.getReservedStock() - quantity);
            } else if (from == OrderStatus.EN_PREPARACION && to == OrderStatus.CANCELADO) {
                // La reserva ya se consumio al entrar en preparacion, solo se restaura el stock
                variant.setStock(variant.getStock() + quantity);
            }
        }
    }
    //-------------------------------------- METODOS AUXILIARES ---------------------------------------------

    /**
     * Buscar un pedido mediante su ID
     *
     * @param orderId identificador del pedido
     * @return pedido encontrado
     * @throws ResourceNotFoundException si el pedido no existe
     */
    private Order findOrderOrException(Integer orderId) {
        return orderRepository.findById(orderId).orElseThrow(
                () -> new ResourceNotFoundException("Order con id: " + orderId + " no encontrada")
        );
    }

    /**
     * Metodo para buscar un usuario mediante su email
     *
     * @param email correo del usuario
     * @return usuario encontrado
     * @throws ResourceNotFoundException si el usuario no existe
     */
    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("Usuario con email: " + email + " no encontrado")
        );
    }

    /**
     * Metodo para buscar una dirección validando que le pertenezca al usuario correcto
     *
     * @param user      Usuario al que le pertenece la dirección
     * @param addressId identificador de la dirección
     * @return dirección encontrada
     * @throws ResourceNotFoundException si la dirección no existe
     * @throws IllegalArgumentException  si la dirección pertenece a otro usuario
     */
    private Address findAddressOrException(User user, Integer addressId) {
        var address = addressRepository.findById(addressId).orElseThrow(
                () -> new ResourceNotFoundException("Dirección no encontrada con el id: " + addressId)
        );
        if (!address.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("La dirección no pertenece al usuario");
        }
        return address;
    }

    /**
     * Busca una variante del producto mediante su {@code ID}
     *
     * @param variantId identificador de la variante
     * @return variante encontrada
     * @throws ResourceNotFoundException si la variable no existe
     */
    private ProductVariant findVariantOrException(Integer variantId) {
        return productVariantRepository.findById(variantId).orElseThrow(
                () -> new ResourceNotFoundException("Variante con id: " + variantId + " no encontrada.")
        );
    }

    /**
     * Metodo para reservar unidades de la variante de un producto
     * sin descontar el stock real.
     * <p>
     * La disponibilidad es {@code stock - reserveStock}; si no alcanza
     * se cancela el pedido.
     *
     * @param variant  variante de producto a reservar
     * @param quantity cantidad a reservar
     * @throws IllegalArgumentException si no hay disponibilidad suficiente
     */
    private void reserveStock(ProductVariant variant, int quantity) {
        int disponible = variant.getAvailableStock();
        if (disponible < quantity) {
            throw new IllegalArgumentException("Solo quedan " + disponible + " unidades de: " + variant.getProduct().getName()
                    + " " + variant.getColor().getName() + "/" + variant.getSize().getName());
        }
        variant.setReservedStock(variant.getReservedStock() + quantity);
    }

    /**
     * Método para generar un número de pedido único,
     * ejemplo {@code ORDEN-2026-0012}
     *
     * @return Número de pedido del usuario
     */
    private String generateOrderNumber() {
        long secuencia = orderRepository.nextSequenceValue();
        String prefijo = "ORDEN-" + LocalDate.now().getYear() + "-";
        return prefijo + String.format("%04d", secuencia);
    }

    /**
     * Convierte una {@code Order} a su DTO de respuesta
     *
     * @param order entidad a convertir
     * @return DTO con CLiente , direccion , items y URL de WhatsApp
     */
    private OrderResponseDTO toOrderResponse(Order order) {
        return new OrderResponseDTO(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getTotal(),
                order.getCreatedAt(),
                order.getExpiresAt(),
                order.getCompletedAt(),
                new CustomerInfo(
                        order.getCustomerName(),
                        order.getCustomerPhone(),
                        order.getCustomerEmail()
                ),
                new DeliveryInfo(
                        order.getDeliveryStreet(),
                        order.getDeliveryDistrict(),
                        order.getDeliveryProvince(),
                        order.getDeliveryDepartment()
                ),
                order.getItems().stream().map(this::toItemResponse).toList(),
                buildWhatsappUrl(order)
        );
    }

    /**
     * Convierte un {@code OrderItem} a su DTO con los snapshots guardados
     *
     * @param item entidad a convertir
     * @return DTO del item
     */
    private OrderItemResponseDTO toItemResponse(OrderItem item) {
        return new OrderItemResponseDTO(
                item.getVariant().getId(),
                item.getProductName(),
                item.getColorName(),
                item.getSizeName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }

    /**
     * Arma el enlace de WhatsApp con el resumen del pedido.
     *
     * @param order pedido a resumir
     * @return URL de {@code wa.me} con el mensaje pre-cargado
     */
    private String buildWhatsappUrl(Order order) {
        String resumen = order.getItems().stream().map(
                item -> item.getQuantity() + "/" + item.getProductName() + " "
                        + item.getColorName() + "/" + item.getSizeName()
        ).reduce((a, b) -> a + ", " + b).orElse("");

        String mesagge = "Hola quiero confirmar el pedido " + order.getOrderNumber()
                + ": " + resumen + "\nTotal: S/" + order.getTotal() + "\nCliente: " + order.getCustomerName();
        String encode = URLEncoder.encode(mesagge, StandardCharsets.UTF_8).replace("+", "%20");
        return "https://wa.me/" + whatsappNumber + "?text=" + encode;
    }

    /**
     * Helper para asignar valores a {@code Order}
     *
     * @param order
     * @param request
     * @param user
     * @param address
     */
    private void setAttributes(Order order, OrderCreateRequestDTO request, User user, Address address) {
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setAddress(address);
        order.setStatus(OrderStatus.PENDIENTE);
        order.setExpiresAt(LocalDateTime.now().plusHours(EXPIRACION_HORAS));
        //SNAPSHOT DE CLIENTE Y DIRECCIÓN
        order.setCustomerName(user.getName() + " " + user.getLastName());
        order.setCustomerPhone(user.getPhone());
        order.setCustomerEmail(user.getEmail());
        order.setDeliveryDepartment(address.getDepartment());
        order.setDeliveryProvince(address.getProvince());
        order.setDeliveryDistrict(address.getDistrict());
        order.setDeliveryStreet(address.getStreetAddress());

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer,Integer> entry :  normalizarItems(request.orderItems()).entrySet()){
            Integer variantId = entry.getKey();
            Integer quantity = entry.getValue();
            ProductVariant variant = findVariantOrException(variantId);
            reserveStock(variant,quantity);
            OrderItem item = new OrderItem();
            item.setVariant(variant);
            item.setProductName(variant.getProduct().getName());
            item.setColorName(variant.getColor().getName());
            item.setSizeName(variant.getSize().getName());
            item.setUnitPrice(variant.getProduct().getPrice());
            item.setQuantity(quantity);
            item.setSubtotal(variant.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(quantity)));
            order.addItem(item);
            total = total.add(item.getSubtotal());
        }
        order.setTotal(total);
    }

}
