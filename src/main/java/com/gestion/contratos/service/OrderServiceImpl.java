package com.gestion.contratos.service;

import com.gestion.contratos.dto.ContractDTO;
import com.gestion.contratos.dto.OrderDTO;
import com.gestion.contratos.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de pedidos
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ContractRepository contractRepository;
    private final ContractService contractService;
    
    // Almacenamiento en memoria para pedidos
    private static final Map<Long, OrderDTO> ordersMap = new ConcurrentHashMap<>();
    private static final AtomicLong sequence = new AtomicLong(1);

    @Override
    public List<OrderDTO> getAllOrders() {
        return new ArrayList<>(ordersMap.values());
    }

    @Override
    public Optional<OrderDTO> getOrderById(Long id) {
        return Optional.ofNullable(ordersMap.get(id));
    }

    @Override
    public List<OrderDTO> getOrdersByContratoId(Long contratoId) {
        return ordersMap.values().stream()
                .filter(order -> order.getContratoId().equals(contratoId))
                .collect(Collectors.toList());
    }

    @Override
    public OrderDTO createOrder(OrderDTO orderDTO) {
        // Validar que el contrato existe
        ContractDTO contract = contractService.getContractById(orderDTO.getContratoId())
                .orElseThrow(() -> new IllegalArgumentException("El contrato con ID " + orderDTO.getContratoId() + " no existe"));
        
        // Validar que el contrato está activo
        if (!"ACTIVO".equals(contract.getEstado())) {
            throw new IllegalArgumentException("No se pueden crear pedidos para contratos que no estén activos");
        }
        
        // Calcular saldo disponible
        BigDecimal saldoDisponible = contract.getPresupuestoTotal().subtract(contract.getPresupuestoEjecutado());
        
        // Validar que hay saldo suficiente
        if (saldoDisponible.compareTo(orderDTO.getMonto()) < 0) {
            throw new IllegalArgumentException("El contrato no tiene saldo suficiente para este pedido. Saldo disponible: " + 
                    saldoDisponible + ", Monto solicitado: " + orderDTO.getMonto());
        }
        
        // Asignar ID y guardar el pedido
        orderDTO.setId(sequence.getAndIncrement());
        orderDTO.setNumeroContrato(contract.getNumero());
        ordersMap.put(orderDTO.getId(), orderDTO);
        
        // Actualizar el presupuesto ejecutado del contrato
        contract.setPresupuestoEjecutado(contract.getPresupuestoEjecutado().add(orderDTO.getMonto()));
        
        // Recalcular porcentaje de ejecución
        int porcentajeEjecucion = contract.getPresupuestoTotal().compareTo(BigDecimal.ZERO) > 0 ?
                contract.getPresupuestoEjecutado().multiply(new BigDecimal("100"))
                        .divide(contract.getPresupuestoTotal(), 0, BigDecimal.ROUND_HALF_UP).intValue() : 0;
        contract.setPorcentajeEjecucion(porcentajeEjecucion);
        
        // Guardar el contrato actualizado
        contractService.saveContract(contract);
        
        return orderDTO;
    }

    @Override
    public OrderDTO updateOrder(Long id, OrderDTO orderDTO) {
        // Verificar que el pedido existe
        OrderDTO existingOrder = getOrderById(id)
                .orElseThrow(() -> new IllegalArgumentException("El pedido con ID " + id + " no existe"));
        
        // Si cambia el monto, ajustar el presupuesto del contrato
        if (orderDTO.getMonto() != null && existingOrder.getMonto().compareTo(orderDTO.getMonto()) != 0) {
            ContractDTO contract = contractService.getContractById(existingOrder.getContratoId())
                    .orElseThrow(() -> new IllegalArgumentException("El contrato asociado no existe"));
            
            // Restar el monto anterior
            contract.setPresupuestoEjecutado(contract.getPresupuestoEjecutado().subtract(existingOrder.getMonto()));
            
            // Validar que hay saldo suficiente para el nuevo monto
            BigDecimal saldoDisponible = contract.getPresupuestoTotal().subtract(contract.getPresupuestoEjecutado());
            if (saldoDisponible.compareTo(orderDTO.getMonto()) < 0) {
                throw new IllegalArgumentException("El contrato no tiene saldo suficiente para este cambio. Saldo disponible: " + 
                        saldoDisponible + ", Monto solicitado: " + orderDTO.getMonto());
            }
            
            // Sumar el nuevo monto
            contract.setPresupuestoEjecutado(contract.getPresupuestoEjecutado().add(orderDTO.getMonto()));
            
            // Recalcular porcentaje de ejecución
            int porcentajeEjecucion = contract.getPresupuestoTotal().compareTo(BigDecimal.ZERO) > 0 ?
                    contract.getPresupuestoEjecutado().multiply(new BigDecimal("100"))
                            .divide(contract.getPresupuestoTotal(), 0, BigDecimal.ROUND_HALF_UP).intValue() : 0;
            contract.setPorcentajeEjecucion(porcentajeEjecucion);
            
            // Guardar el contrato actualizado
            contractService.saveContract(contract);
        }
        
        // Mantener el ID y el contrato asociado
        orderDTO.setId(id);
        orderDTO.setContratoId(existingOrder.getContratoId());
        orderDTO.setNumeroContrato(existingOrder.getNumeroContrato());
        
        // Actualizar el pedido
        ordersMap.put(id, orderDTO);
        
        return orderDTO;
    }
}