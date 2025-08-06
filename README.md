# Sistema de Gestión de Contratos

## 1. Descripción General del Proyecto

El Sistema de Gestión de Contratos es una aplicación web desarrollada con Spring Boot que permite administrar contratos, realizar seguimiento de su ejecución presupuestaria, generar alertas y gestionar pedidos asociados. El sistema está diseñado siguiendo una arquitectura en capas y principios REST para facilitar su mantenimiento y escalabilidad.

## 2. Arquitectura del Sistema

### Arquitectura en Capas

```
+-------------------+
|    Clientes       |
| (Navegador/App)   |
+--------+----------+
         |
         | HTTP/REST
         v
+-------------------+
|   Controladores   |  <-- Capa de Presentación (API REST)
+--------+----------+
         |
         v
+-------------------+
|    Servicios      |  <-- Capa de Lógica de Negocio
+--------+----------+
         |
         v
+-------------------+
|   Repositorios    |  <-- Capa de Acceso a Datos
+--------+----------+
         |
         v
+-------------------+
| Almacenamiento    |  <-- Capa de Persistencia (En memoria para MVP)
+-------------------+
```

### Componentes Principales

1. **Controladores REST**: Exponen los endpoints de la API y manejan las solicitudes HTTP.
2. **Servicios**: Implementan la lógica de negocio y las reglas de validación.
3. **Repositorios**: Proporcionan acceso a los datos y abstraen la capa de persistencia.
4. **DTOs (Data Transfer Objects)**: Encapsulan los datos que se transfieren entre capas.
5. **Manejador Global de Excepciones**: Centraliza el manejo de errores para proporcionar respuestas consistentes.

## 3. Diagrama de Secuencia

### Creación de un Pedido

```
+--------+      +------------------+      +---------------+      +------------------+      +------------------+
| Cliente |      | OrderController |      | OrderService  |      | ContractService |      | ContractRepository |
+--------+      +------------------+      +---------------+      +------------------+      +------------------+
    |                    |                      |                       |                       |
    | POST /api/orders   |                      |                       |                       |
    |------------------->|                      |                       |                       |
    |                    |                      |                       |                       |
    |                    | createOrder(orderDTO)|                       |                       |
    |                    |--------------------->|                       |                       |
    |                    |                      |                       |                       |
    |                    |                      | getContractById(id)   |                       |
    |                    |                      |---------------------->|                       |
    |                    |                      |                       |                       |
    |                    |                      |                       | findById(id)          |
    |                    |                      |                       |---------------------->|
    |                    |                      |                       |                       |
    |                    |                      |                       |<----------------------|
    |                    |                      |<----------------------|                       |
    |                    |                      |                       |                       |
    |                    |                      | Validar saldo         |                       |
    |                    |                      | disponible            |                       |
    |                    |                      |-------+               |                       |
    |                    |                      |       |               |                       |
    |                    |                      |<------+               |                       |
    |                    |                      |                       |                       |
    |                    |                      | Guardar pedido        |                       |
    |                    |                      |-------+               |                       |
    |                    |                      |       |               |                       |
    |                    |                      |<------+               |                       |
    |                    |                      |                       |                       |
    |                    |                      | Actualizar contrato   |                       |
    |                    |                      |---------------------->|                       |
    |                    |                      |                       |                       |
    |                    |                      |                       | save(contractDTO)     |
    |                    |                      |                       |---------------------->|
    |                    |                      |                       |                       |
    |                    |                      |                       |<----------------------|
    |                    |                      |<----------------------|                       |
    |                    |<---------------------|                       |                       |
    |                    |                      |                       |                       |
    | 201 Created        |                      |                       |                       |
    |<-------------------|                      |                       |                       |
    |                    |                      |                       |                       |
```

## 4. Diagrama de Flujo de Datos

```
+-------------+     +-------------+     +-------------+     +-------------+
|             |     |             |     |             |     |             |
|   Cliente   +---->+  Contratos  +---->+   Pedidos   +---->+   Alertas   |
|             |     |             |     |             |     |             |
+-------------+     +------+------+     +-------------+     +-------------+
                           |
                           v
                    +-------------+
                    |             |
                    |  Dashboard  |
                    |             |
                    +-------------+
```

### Flujos Principales:

1. **Gestión de Contratos**:
   - Entrada: Datos del contrato (cliente, responsable, fechas, presupuesto)
   - Proceso: Validación, almacenamiento
   - Salida: Contrato creado/actualizado

2. **Gestión de Pedidos**:
   - Entrada: Datos del pedido (contrato asociado, monto, descripción)
   - Proceso: Validación de saldo disponible, actualización de presupuesto ejecutado
   - Salida: Pedido creado/actualizado, contrato actualizado

3. **Generación de Alertas**:
   - Entrada: Contratos activos
   - Proceso: Análisis de fechas, presupuestos y ejecución
   - Salida: Alertas por vencimiento, presupuesto bajo o ejecución baja

4. **Dashboard**:
   - Entrada: Datos de contratos, pedidos y alertas
   - Proceso: Cálculo de estadísticas y métricas
   - Salida: Resumen visual del estado del sistema

## 5. Estructura de Paquetes

```
com.gestion.contratos
├── controller        # Controladores REST
│   ├── ContractController.java
│   ├── OrderController.java
│   ├── AlertController.java
│   └── DashboardController.java
├── service           # Servicios de negocio
│   ├── ContractService.java
│   ├── ContractServiceImpl.java
│   ├── OrderService.java
│   ├── OrderServiceImpl.java
│   ├── AlertService.java
│   ├── AlertServiceImpl.java
│   ├── DashboardService.java
│   └── DashboardServiceImpl.java
├── repository        # Repositorios de datos
│   ├── ContractRepository.java
│   └── InMemoryContractRepository.java
├── dto               # Objetos de transferencia de datos
│   ├── ContractDTO.java
│   ├── OrderDTO.java
│   ├── AlertDTO.java
│   └── DashboardStatsDTO.java
├── config            # Configuraciones
│   └── GlobalExceptionHandler.java
└── ContratosApplication.java  # Clase principal
```

## 6. API REST

### Contratos
- `GET /api/contracts`: Obtiene todos los contratos
- `GET /api/contracts/{id}`: Obtiene un contrato por ID
- `GET /api/contracts/estado/{estado}`: Obtiene contratos por estado
- `POST /api/contracts`: Crea un nuevo contrato
- `PUT /api/contracts/{id}`: Actualiza un contrato existente

### Pedidos
- `GET /api/orders`: Obtiene todos los pedidos
- `GET /api/orders/{id}`: Obtiene un pedido por ID
- `GET /api/orders/contrato/{contratoId}`: Obtiene pedidos por contrato
- `POST /api/orders`: Crea un nuevo pedido
- `PUT /api/orders/{id}`: Actualiza un pedido existente

### Alertas
- `GET /api/alerts`: Obtiene todas las alertas activas
- `GET /api/alerts/generate`: Fuerza la generación de alertas

### Dashboard
- `GET /api/dashboard/stats`: Obtiene estadísticas para el dashboard

## 7. Modelo de Datos

### ContractDTO
- `id`: Identificador único
- `numero`: Número de contrato
- `nombre`: Nombre descriptivo
- `cliente`: Cliente asociado
- `responsable`: Persona responsable
- `fechaInicio`: Fecha de inicio
- `fechaFin`: Fecha de finalización
- `presupuestoTotal`: Presupuesto total asignado
- `presupuestoEjecutado`: Presupuesto consumido
- `estado`: Estado del contrato (ACTIVO, FINALIZADO, CANCELADO)
- `porcentajeEjecucion`: Porcentaje de ejecución
- `descripcion`: Descripción detallada
- `categoria`: Categoría del contrato

### OrderDTO
- `id`: Identificador único
- `contratoId`: ID del contrato asociado
- `numeroContrato`: Número del contrato asociado
- `numeroPedido`: Número de pedido
- `descripcion`: Descripción del pedido
- `fechaPedido`: Fecha de solicitud
- `fechaEntrega`: Fecha de entrega
- `monto`: Monto del pedido
- `estado`: Estado del pedido (PENDIENTE, ENTREGADO, CANCELADO)
- `solicitante`: Persona que solicita
- `proveedor`: Proveedor asociado
- `observaciones`: Observaciones adicionales

### AlertDTO
- `id`: Identificador único
- `tipo`: Tipo de alerta (VENCIMIENTO, PRESUPUESTO_BAJO, EJECUCION_BAJA)
- `mensaje`: Mensaje descriptivo
- `severidad`: Nivel de severidad (ALTA, MEDIA, BAJA)
- `fecha`: Fecha de generación
- `contratoId`: ID del contrato asociado
- `numeroContrato`: Número del contrato
- `nombreContrato`: Nombre del contrato
- Campos específicos según el tipo de alerta

## 8. Próximos Pasos

1. **Integración con Base de Datos**: Migrar de la implementación en memoria a una base de datos relacional.
2. **Integración con Google Drive**: Implementar la lectura/escritura de datos desde/hacia Google Drive.
3. **Autenticación y Autorización**: Implementar seguridad con Spring Security.
4. **Frontend**: Desarrollar la interfaz de usuario con React o Angular.
5. **Reportes**: Implementar generación de reportes en PDF y Excel.
6. **Notificaciones**: Integrar sistema de notificaciones por email o SMS.

## 9. Consideraciones Técnicas

- **Versión de Java**: 17
- **Framework**: Spring Boot 3.1.5
- **Dependencias principales**: Spring Web, Lombok, DevTools
- **Perfiles de Configuración**: local, demo
- **Programación de Tareas**: Generación automática de alertas cada 24 horas
- **CORS**: Habilitado para desarrollo

Esta documentación proporciona una visión general del sistema, su arquitectura y componentes principales. Los diagramas incluidos ayudan a visualizar la estructura y los flujos de datos del sistema.