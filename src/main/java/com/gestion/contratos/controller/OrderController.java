package com.gestion.contratos.controller;

import com.gestion.contratos.dto.OrderDTO;
import com.gestion.contratos.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de pedidos
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permitir solicitudes desde cualquier origen para desarrollo
public class OrderController {

    private final OrderService orderService;

    /**
     * Obtiene todos los pedidos
     * @return Lista de pedidos
     */
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    /**
     * Obtiene un pedido por su ID
     * @param id ID del pedido
     * @return Pedido encontrado o 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Obtiene los pedidos asociados a un contrato
     * @param contratoId ID del contrato
     * @return Lista de pedidos del contrato
     */
    @GetMapping("/contrato/{contratoId}")
    public ResponseEntity<List<OrderDTO>> getOrdersByContratoId(@PathVariable Long contratoId) {
        return ResponseEntity.ok(orderService.getOrdersByContratoId(contratoId));
    }

    /**
     * Crea un nuevo pedido
     * @param orderDTO Datos del pedido a crear
     * @return Pedido creado
     */
    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@RequestBody OrderDTO orderDTO) {
        try {
            OrderDTO createdOrder = orderService.createOrder(orderDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch (IllegalArgumentException e) {
            // El manejo detallado del error se realiza en GlobalExceptionHandler
            throw e;
        }
    }

    /**
     * Actualiza un pedido existente
     * @param id ID del pedido a actualizar
     * @param orderDTO Datos actualizados del pedido
     * @return Pedido actualizado o 404 si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<OrderDTO> updateOrder(@PathVariable Long id, @RequestBody OrderDTO orderDTO) {
        try {
            OrderDTO updatedOrder = orderService.updateOrder(id, orderDTO);
            return ResponseEntity.ok(updatedOrder);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("no existe")) {
                return ResponseEntity.notFound().build();
            }
            // Otros errores se manejan en GlobalExceptionHandler
            throw e;
        }
    }
}