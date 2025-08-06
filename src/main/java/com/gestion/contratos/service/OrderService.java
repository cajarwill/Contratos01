package com.gestion.contratos.service;

import com.gestion.contratos.dto.OrderDTO;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz para el servicio de pedidos
 */
public interface OrderService {
    
    /**
     * Obtiene todos los pedidos
     * @return Lista de pedidos
     */
    List<OrderDTO> getAllOrders();
    
    /**
     * Obtiene un pedido por su ID
     * @param id ID del pedido
     * @return Pedido encontrado o vacío si no existe
     */
    Optional<OrderDTO> getOrderById(Long id);
    
    /**
     * Obtiene los pedidos asociados a un contrato
     * @param contratoId ID del contrato
     * @return Lista de pedidos del contrato
     */
    List<OrderDTO> getOrdersByContratoId(Long contratoId);
    
    /**
     * Crea un nuevo pedido
     * @param orderDTO Datos del pedido a crear
     * @return Pedido creado
     * @throws IllegalArgumentException si el contrato no existe o no tiene saldo suficiente
     */
    OrderDTO createOrder(OrderDTO orderDTO);
    
    /**
     * Actualiza un pedido existente
     * @param id ID del pedido a actualizar
     * @param orderDTO Datos actualizados del pedido
     * @return Pedido actualizado
     * @throws IllegalArgumentException si el pedido no existe
     */
    OrderDTO updateOrder(Long id, OrderDTO orderDTO);
}