# 🛒 Order Management Microservice

> **Ejercicio Práctico — Java + Spring Boot**  
> Evaluación: Arquitectura Hexagonal + Principios SOLID | Nivel Junior

Microservicio de gestión de **órdenes de compra** desarrollado con **Java 17 + Spring Boot 3**, aplicando estrictamente Arquitectura Hexagonal (Ports & Adapters), Principios SOLID, Clean Code y eventos de dominio simples.

---

## 📌 ¿Qué hace este sistema?

El sistema permite gestionar el ciclo de vida de una orden de compra:

| Operación | Descripción |
|-----------|-------------|
| **Crear** | Crea una nueva orden con cliente, productos y calcula el total automáticamente |
| **Confirmar** | Cambia el estado de `CREATED` → `CONFIRMED` |
| **Cancelar** | Cambia el estado de `CREATED` → `CANCELLED` |
| **Obtener** | Consulta una orden existente por su ID |

Cada orden tiene: `id`, `customerId`, `products`, `totalAmount` y `status` (`CREATED`, `CONFIRMED`, `CANCELLED`).

---

## 🏛️ ¿Por qué Arquitectura Hexagonal?

La **Arquitectura Hexagonal** (también llamada *Ports & Adapters*, propuesta por Alistair Cockburn) resuelve un problema clásico: **el código de negocio mezclado con detalles técnicos** (base de datos, HTTP, frameworks).

### El principio fundamental

```
El dominio es el centro. Todo lo demás gira alrededor de él.
El dominio no sabe que existe Spring, JPA, HTTP ni ningún framework.
```

### ¿Cómo funciona?

- **Puertos de entrada (driving ports):** Interfaces que el mundo exterior usa para comunicarse con la aplicación (ej: `CreateOrderUseCase`). Los implementa la capa de aplicación.
- **Puertos de salida (driven ports):** Interfaces que la aplicación necesita del mundo exterior (ej: `OrderRepositoryPort`). Los implementa la infraestructura.
- **Adaptadores:** Clases que conectan el mundo exterior con los puertos. Un controlador REST *es* un adaptador de entrada. Un repositorio JPA *es* un adaptador de salida.

### Beneficios concretos que esto aporta al proyecto

| Beneficio | Cómo se ve en el código |
|-----------|------------------------|
| **Testeable sin Spring** | Los tests no levantan el contexto Spring. Usan fake adapters puros. |
| **Intercambiable** | `InMemoryOrderRepositoryAdapter` y `JpaOrderRepositoryAdapter` son intercambiables. El dominio no nota la diferencia. |
| **El dominio no depende de frameworks** | `Order.java` no tiene ni un `import org.springframework.*` ni `import jakarta.persistence.*` |
| **Cambio sin miedo** | Cambiar de H2 a PostgreSQL no toca ni una línea del dominio ni de los servicios de aplicación. |

---

## 🗂️ Estructura del proyecto

```
src/main/java/org/example/
│
├── 📦 domain/                              ← NÚCLEO — sin imports de Spring ni JPA
│   ├── model/
│   │   ├── Order.java                      ← Entidad rica con comportamiento y eventos
│   │   ├── Product.java                    ← Producto con id, nombre y precio
│   │   └── OrderStatus.java               ← Enum: CREATED | CONFIRMED | CANCELLED
│   │
│   ├── valueobject/
│   │   ├── OrderId.java                    ← Identidad de la orden (UUID inmutable)
│   │   ├── CustomerId.java                 ← Identidad del cliente (String validado)
│   │   └── Money.java                      ← Valor monetario (no negativo, inmutable)
│   │
│   ├── event/
│   │   ├── DomainEvent.java                ← Clase base: eventId + occurredOn
│   │   ├── OrderCreatedEvent.java          ← Evento: orden creada
│   │   ├── OrderConfirmedEvent.java        ← Evento: orden confirmada
│   │   └── OrderCancelledEvent.java        ← Evento: orden cancelada
│   │
│   └── exception/
│       ├── InvalidOrderStateException.java ← Se lanza al confirmar/cancelar en estado inválido
│       └── OrderNotFoundException.java     ← Se lanza cuando no existe la orden
│
├── 📦 application/                         ← CASOS DE USO — orquestación pura
│   ├── port/
│   │   ├── in/                             ← Puertos de ENTRADA (driving ports)
│   │   │   ├── CreateOrderUseCase.java
│   │   │   ├── ConfirmOrderUseCase.java
│   │   │   ├── CancelOrderUseCase.java
│   │   │   └── GetOrderUseCase.java
│   │   └── out/                            ← Puertos de SALIDA (driven ports)
│   │       ├── OrderRepositoryPort.java    ← Contrato: save + findById
│   │       └── DomainEventPublisher.java   ← Contrato: publish(events)
│   │
│   ├── command/
│   │   └── CreateOrderCommand.java         ← Record: datos de entrada para crear orden
│   │
│   ├── response/
│   │   └── OrderResponse.java              ← Record: datos de salida de cualquier caso de uso
│   │
│   └── usecase/                            ← Implementaciones de los puertos de entrada
│       ├── CreateOrderService.java
│       ├── ConfirmOrderService.java
│       ├── CancelOrderService.java
│       └── GetOrderService.java
│
└── 📦 infrastructure/                      ← ADAPTADORES — detalles técnicos
    ├── entrypoints/
    │   └── rest/                           ← Adaptador de ENTRADA (HTTP)
    │       ├── OrderController.java        ← Recibe HTTP, llama puertos de entrada
    │       ├── GlobalExceptionHandler.java ← Traduce excepciones a códigos HTTP
    │       ├── dto/
    │       │   ├── CreateOrderRequestDTO.java
    │       │   └── OrderResponseDTO.java
    │       └── mapper/
    │           └── OrderRestMapper.java    ← Mapea DTO ↔ Command/Response
    │
    ├── drivenadapters/
    │   ├── persistence/                    ← Adaptadores de SALIDA (base de datos)
    │   │   ├── entity/
    │   │   │   ├── OrderJpaEntity.java     ← @Entity JPA (solo en infraestructura)
    │   │   │   └── ProductJpaEntity.java
    │   │   ├── repository/
    │   │   │   └── SpringOrderRepository.java  ← JpaRepository de Spring Data
    │   │   ├── mapper/
    │   │   │   └── OrderPersistenceMapper.java ← Mapea JPA Entity ↔ Order (dominio)
    │   │   ├── JpaOrderRepositoryAdapter.java  ← Adaptador @Primary (producción con H2)
    │   │   └── InMemoryOrderRepositoryAdapter.java ← Segundo adaptador simulado
    │   │
    │   └── eventpublisher/
    │       └── LogDomainEventPublisher.java ← Adaptador simulado: imprime eventos en consola
    │
    └── config/
        └── UseCaseConfig.java              ← Registra los @Bean de los casos de uso
```

---

## 🔄 Flujo completo de una petición

### Ejemplo: `POST /orders` (Crear una orden)

```
┌─────────────────────────────────────────────────────────────────────┐
│  CLIENTE (Postman / Frontend)                                        │
│  POST /orders  { customerId: "c1", products: [...] }                │
└──────────────────────────┬──────────────────────────────────────────┘
                           │ HTTP Request
                           ▼
┌─────────────────────────────────────────────────────────────────────┐
│  INFRAESTRUCTURA — Adaptador de Entrada                             │
│  OrderController.java                                               │
│  • Recibe CreateOrderRequestDTO                                     │
│  • Llama a OrderRestMapper.toCommand() → CreateOrderCommand         │
│  • Invoca: createOrderUseCase.createOrder(command)                  │
└──────────────────────────┬──────────────────────────────────────────┘
                           │ CreateOrderCommand (record)
                           ▼
┌─────────────────────────────────────────────────────────────────────┐
│  APLICACIÓN — Caso de Uso                                           │
│  CreateOrderService.java                                            │
│  1. Convierte command → objetos de dominio (CustomerId, Product...) │
│  2. new Order(customerId, products)  ← reglas de negocio aquí      │
│  3. orderRepository.save(order)      ← puerto de salida            │
│  4. eventPublisher.publish(order.pullDomainEvents())                │
│  5. return OrderResponse.from(order)                                │
└──────────────┬──────────────────────────┬───────────────────────────┘
               │ OrderRepositoryPort       │ DomainEventPublisher
               ▼                          ▼
┌──────────────────────────┐  ┌───────────────────────────────────────┐
│  INFRAESTRUCTURA —       │  │  INFRAESTRUCTURA —                    │
│  Adaptador JPA           │  │  Adaptador de Eventos                 │
│  JpaOrderRepositoryAdapter│  │  LogDomainEventPublisher              │
│  • toJpaEntity(order)    │  │  • Imprime en consola con Logger       │
│  • springRepository.save │  │  • (En prod: publicaría a Kafka/MQ)   │
│  • H2 in-memory DB       │  └───────────────────────────────────────┘
└──────────────────────────┘
               │ respuesta sube
               ▼
┌─────────────────────────────────────────────────────────────────────┐
│  INFRAESTRUCTURA — Adaptador de Entrada (respuesta)                 │
│  OrderController → OrderRestMapper.toDTO() → OrderResponseDTO       │
│  HTTP 201 Created + JSON                                            │
└─────────────────────────────────────────────────────────────────────┘
```

> 🔑 **Clave:** `CreateOrderService` nunca importa `OrderController`, ni `JpaOrderRepositoryAdapter`.  
> Solo habla con **interfaces** (`OrderRepositoryPort`, `DomainEventPublisher`). Eso es inversión de dependencias.

---

## 🧱 Principios SOLID — Dónde y cómo se aplicaron

### S — Single Responsibility Principle
> *"Cada clase tiene una única razón para cambiar."*

| Clase | Su única responsabilidad |
|-------|--------------------------|
| `Order` | Contener el estado de una orden y sus reglas de negocio |
| `CreateOrderService` | Orquestar la creación de una orden |
| `OrderController` | Recibir peticiones HTTP y devolver respuestas |
| `OrderPersistenceMapper` | Traducir entre entidades JPA y objetos de dominio |
| `OrderRestMapper` | Traducir entre DTOs REST y objetos de aplicación |
| `LogDomainEventPublisher` | Publicar eventos de dominio (simulado en consola) |
| `GlobalExceptionHandler` | Traducir excepciones de dominio a respuestas HTTP |

Si mañana cambias el formato de respuesta HTTP, solo tocas `OrderRestMapper`. El dominio no se entera.

---

### O — Open/Closed Principle
> *"Abierto para extensión, cerrado para modificación."*

**¿Cómo se aplica?**  
Para agregar un nuevo caso de uso (ej: `UpdateOrderUseCase`), simplemente creas:
- Una interfaz nueva en `application/port/in/`
- Una implementación nueva en `application/usecase/`
- Un `@Bean` nuevo en `UseCaseConfig`

**No modificas** `OrderController`, ni los servicios existentes, ni el dominio.

Las reglas de negocio en `Order` (confirmar, cancelar) están cerradas a modificación: si necesitas una nueva transición de estado, extiendes con un nuevo método, no modificas los existentes.

---

### L — Liskov Substitution Principle
> *"Las implementaciones deben poder sustituirse por cualquier otra implementación del mismo contrato."*

`OrderRepositoryPort` tiene dos implementaciones:
```
OrderRepositoryPort
    ├── JpaOrderRepositoryAdapter     (producción — H2 con JPA)
    └── InMemoryOrderRepositoryAdapter (tests/demo — ConcurrentHashMap)
```
`CreateOrderService` recibe un `OrderRepositoryPort`. No importa cuál de las dos implementaciones reciba: **el comportamiento es el mismo**. Si mañana agregas `MongoOrderRepositoryAdapter`, tampoco hay que tocar nada.

Lo mismo aplica para `DomainEventPublisher`: `LogDomainEventPublisher` puede sustituirse por `KafkaEventPublisher` sin romper nada.

---

### I — Interface Segregation Principle
> *"Los clientes no deben depender de interfaces que no usan."*

Los puertos de entrada están **divididos por caso de uso**, no en una sola interfaz gigante:

```java
// ✅ Así: 4 interfaces pequeñas y específicas
CreateOrderUseCase   → createOrder(command)
ConfirmOrderUseCase  → confirmOrder(orderId)
CancelOrderUseCase   → cancelOrder(orderId)
GetOrderUseCase      → getOrderById(orderId)
```

`OrderController` depende de las 4, pero si mañana creas un controlador que solo consulta, solo inyecta `GetOrderUseCase`. No arrastra dependencias que no necesita.

---

### D — Dependency Inversion Principle
> *"Los módulos de alto nivel no deben depender de módulos de bajo nivel. Ambos deben depender de abstracciones."*

Este es el pilar de toda la arquitectura hexagonal en este proyecto:

```
DOMINIO (alto nivel) — no depende de nada externo

APLICACIÓN (alto nivel) — depende de interfaces, no de implementaciones:
  ✅ depende de: OrderRepositoryPort (interfaz)
  ✅ depende de: DomainEventPublisher (interfaz)
  ❌ NO depende de: JpaOrderRepositoryAdapter, H2, Spring

INFRAESTRUCTURA (bajo nivel) — implementa las interfaces:
  JpaOrderRepositoryAdapter implements OrderRepositoryPort
  LogDomainEventPublisher    implements DomainEventPublisher
```

`UseCaseConfig` es quien conecta todo usando Spring IoC:
```java
@Bean
public CreateOrderUseCase createOrderUseCase(
        OrderRepositoryPort repo,          // Spring inyecta JpaOrderRepositoryAdapter
        DomainEventPublisher publisher) {  // Spring inyecta LogDomainEventPublisher
    return new CreateOrderService(repo, publisher);
}
```

---

## 🧠 Decisiones de diseño

### 1. Entidad `Order` con comportamiento rico (Non-Anemic Domain Model)

`Order` **no es un simple contenedor de datos**. Contiene la lógica de negocio:

```java
public void confirm() {
    if (status != OrderStatus.CREATED) {
        throw new InvalidOrderStateException("Solo se pueden confirmar órdenes en estado CREATED...");
    }
    this.status = OrderStatus.CONFIRMED;
    domainEvents.add(new OrderConfirmedEvent(id.getValue(), customerId.getValue()));
}
```

- No tiene setters públicos innecesarios.
- El total se calcula automáticamente: `this.totalAmount = calculateTotal()`.
- El estado inicial es siempre `CREATED`.
- Protege sus invariantes: no puedes crear una orden sin productos.

---

### 2. Value Objects — `OrderId`, `CustomerId`, `Money`

En vez de usar `String id` y `double amount` primitivos, se usan Value Objects inmutables que encapsulan sus propias validaciones:

```java
// ✅ Así: el tipo mismo garantiza que el valor es válido
Money.of(-10.0)      // → IllegalArgumentException: "El dinero no puede ser negativo"
CustomerId.of("  ")  // → IllegalArgumentException: "El customerId no puede ser vacío"
OrderId.generate()   // → UUID automático
```

Ventaja: si pasas un `Money` como argumento, ya sabes que es válido. No necesitas validar en cada método.

---

### 3. Eventos de dominio simples

Cuando algo importante ocurre en el dominio, `Order` lo registra como un evento:

```
new Order(...)  → registra OrderCreatedEvent
order.confirm() → registra OrderConfirmedEvent
order.cancel()  → registra OrderCancelledEvent
```

El servicio de aplicación los recoge **después de persistir** con `pullDomainEvents()` y los publica. El dominio no sabe quién publica ni cómo.

Patrón usado: **Outbox pattern simplificado** — primero guarda, luego publica.

---

### 4. Constructor Injection sin `@Autowired`

```java
// ❌ Evitado:
@Autowired
private OrderRepositoryPort repo;

// ✅ Usado:
public CreateOrderService(OrderRepositoryPort repo, DomainEventPublisher publisher) {
    this.orderRepository = repo;
    this.eventPublisher = publisher;
}
```

Los `@Bean` se declaran explícitamente en `UseCaseConfig`. Esto permite instanciar los servicios en tests sin levantar Spring en absoluto.

---

### 5. Dos adaptadores de persistencia intercambiables

| Adaptador | Cuándo se usa | Cómo |
|-----------|--------------|------|
| `JpaOrderRepositoryAdapter` | Producción | `@Primary` — Spring lo inyecta por defecto |
| `InMemoryOrderRepositoryAdapter` | Tests / demos | Sin `@Component` — se instancia manualmente |

---

### 6. Clean Code — nombres expresivos

```java
// ✅ Nombres que se explican solos:
order.confirm()             // en vez de: order.setStatus(CONFIRMED)
order.pullDomainEvents()    // en vez de: order.getEvents()
CustomerId.of("c1")        // en vez de: new CustomerId("c1")
OrderResponse.from(order)  // Factory method expresivo
```

---

## ⚙️ Tecnologías utilizadas y para qué

| Tecnología | Versión | ¿Para qué se usa en este proyecto? |
|------------|---------|-------------------------------------|
| **Java 17** | 17 LTS | Lenguaje principal. Se usan `record`, `sealed`, pattern matching y `List.copyOf()` |
| **Spring Boot** | 3.x | Framework web (REST controller, IoC container). Solo en la capa de infraestructura |
| **Spring Web (MVC)** | 3.x | `@RestController`, `@RequestMapping`, `@RestControllerAdvice` — solo en el adaptador REST |
| **Spring Data JPA** | 3.x | `JpaRepository` para el adaptador de persistencia. El dominio nunca lo importa |
| **H2 Database** | Embebida | Base de datos en memoria. Arranca automáticamente, sin configuración extra |
| **Hibernate** | 6.x | ORM que usa JPA por debajo. Gestiona las tablas `ORDER_TABLE` y `PRODUCT_ITEM` |
| **JUnit 5** | 5.x | Framework de tests unitarios. Usado para los 33 tests del proyecto |
| **Gradle** | 8.x | Herramienta de build. Compila, ejecuta tests y empaqueta el JAR |

### ¿Por qué Spring solo en infraestructura?

```
domain/      → java puro. Sin imports de Spring.
application/ → java puro. Sin imports de Spring.
infrastructure/ → aquí viven @Component, @RestController, @Entity, @Primary, etc.
```

Si el día de mañana migras de Spring a Quarkus o Micronaut, solo reescribes la capa de infraestructura. El dominio y la aplicación **no se tocan**.

---

## 🚀 Cómo ejecutar

```bash
# Clonar y ejecutar
./gradlew bootRun
```

La aplicación arranca en **`http://localhost:8080`**

> H2 se crea automáticamente. No necesitas instalar ninguna base de datos.

---

## 📡 Endpoints — Guía para Postman

### 1. ✅ Crear una orden
```
POST http://localhost:8080/orders
Content-Type: application/json
```
**Body:**
```json
{
  "customerId": "cliente-001",
  "products": [
    { "id": "p1", "name": "Laptop",  "price": 1500.0 },
    { "id": "p2", "name": "Mouse",   "price": 25.0   },
    { "id": "p3", "name": "Teclado", "price": 75.0   }
  ]
}
```
**Respuesta `201 Created`:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "cliente-001",
  "products": [
    { "id": "p1", "name": "Laptop",  "price": 1500.0 },
    { "id": "p2", "name": "Mouse",   "price": 25.0   },
    { "id": "p3", "name": "Teclado", "price": 75.0   }
  ],
  "totalAmount": 1600.0,
  "status": "CREATED"
}
```

---

### 2. ✅ Confirmar una orden
```
PUT http://localhost:8080/orders/{id}/confirm
```
**Respuesta `200 OK`:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "cliente-001",
  "products": [...],
  "totalAmount": 1600.0,
  "status": "CONFIRMED"
}
```

---

### 3. ✅ Cancelar una orden
```
PUT http://localhost:8080/orders/{id}/cancel
```
**Respuesta `200 OK`:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "cliente-001",
  "products": [...],
  "totalAmount": 1600.0,
  "status": "CANCELLED"
}
```

---

### 4. ✅ Obtener una orden por ID
```
GET http://localhost:8080/orders/{id}
```
**Respuesta `200 OK`:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "cliente-001",
  "products": [...],
  "totalAmount": 1600.0,
  "status": "CREATED"
}
```

---

### ❌ Respuestas de error

| HTTP | Cuándo ocurre | Ejemplo |
|------|--------------|---------|
| `404 Not Found` | La orden con ese ID no existe | GET de un ID inválido |
| `409 Conflict` | Confirmar/cancelar una orden que no está en `CREATED` | Confirmar una ya `CONFIRMED` |
| `400 Bad Request` | Datos de entrada inválidos | `customerId` vacío, sin productos, precio negativo |

**Ejemplo de error `409`:**
```json
{
  "timestamp": "2026-02-24T10:30:00",
  "error": "Solo se pueden confirmar órdenes en estado CREATED. Estado actual: CONFIRMED"
}
```

---

## 🧪 Tests — 33 en total, todos pasan

```bash
./gradlew test
```

### Resultados

| Clase de test | Tests | Qué verifica |
|---------------|:-----:|--------------|
| `OrderTest` | 14 | Dominio completo: creación, estados, totales, eventos de dominio, value objects |
| `CreateOrderServiceTest` | 4 | Caso de uso crear: éxito, evento publicado, lista vacía, customerId en blanco |
| `ConfirmOrderServiceTest` | 5 | Caso de uso confirmar: éxito, evento publicado, no encontrada, estados inválidos |
| `CancelOrderServiceTest` | 5 | Caso de uso cancelar: éxito, evento publicado, no encontrada, estados inválidos |
| `GetOrderServiceTest` | 5 | Caso de uso obtener: éxito, detalles, no encontrada, estado confirmado/cancelado |
| **TOTAL** | **33** | ✅ **BUILD SUCCESSFUL — 0 fallos** |

### ¿Cómo funcionan los tests? — Sin Spring, sin base de datos

Los tests usan **fake adapters**: implementaciones anónimas de los puertos que simulan el comportamiento real:

```java
// Fake repositorio en memoria — no se necesita Spring ni H2
fakeRepository = new OrderRepositoryPort() {
    @Override
    public Order save(Order order) { store.put(order.getId().getValue(), order); return order; }
    @Override
    public Optional<Order> findById(String id) { return Optional.ofNullable(store.get(id)); }
};

// Fake publisher — captura los eventos publicados para verificarlos
fakePublisher = events -> publishedEvents.addAll(events);

// Instancia el servicio directamente, sin Spring
confirmOrderService = new ConfirmOrderService(fakeRepository, fakePublisher);
```

Esto garantiza que los tests son **rápidos**, **deterministas** y **aislados del framework**.

---

## 🎁 Bonus implementados

| Bonus | Estado | Dónde está |
|-------|--------|-----------|
| Pruebas unitarias del dominio | ✅ | `OrderTest.java` — 14 tests |
| Prueba unitaria de un caso de uso | ✅ | 4 clases de test — 19 tests de servicios |
| Segundo adaptador de salida simulado | ✅ | `InMemoryOrderRepositoryAdapter` + `LogDomainEventPublisher` |
| Manejo de eventos de dominio simples | ✅ | `OrderCreatedEvent`, `OrderConfirmedEvent`, `OrderCancelledEvent` con `pullDomainEvents()` |

---

## 📋 Checklist de evaluación

### Arquitectura Hexagonal
- [x] ¿El dominio está completamente desacoplado? → `Order.java` no tiene ningún import de Spring/JPA
- [x] ¿Los adapters implementan puertos? → `JpaOrderRepositoryAdapter implements OrderRepositoryPort`
- [x] ¿El flujo va de afuera hacia adentro? → HTTP → Controller → UseCase → Domain → Repository
- [x] ¿Los use cases no dependen de Spring? → `CreateOrderService` es Java puro, instanciable sin framework

### Principios SOLID
- [x] ¿Cada clase tiene una responsabilidad clara? → Ver tabla S en sección SOLID
- [x] ¿Las reglas de negocio están abiertas a extensión pero cerradas a modificación? → Nuevos casos de uso no tocan los existentes
- [x] ¿Las implementaciones de los puertos respetan los contratos? → `InMemoryOrderRepositoryAdapter` y `JpaOrderRepositoryAdapter` son intercambiables
- [x] ¿Los puertos están correctamente divididos? → 4 puertos de entrada + 2 de salida
- [x] ¿El dominio no depende de infraestructura? → Confirmado: cero imports de infra en domain/

### Clean Code
- [x] Métodos pequeños → `confirm()`, `cancel()`, `calculateTotal()`: menos de 10 líneas cada uno
- [x] Nombres claros → `pullDomainEvents()`, `Money.of()`, `OrderResponse.from()`
- [x] No lógica duplicada → la lógica de validación vive en el dominio, no en los servicios
- [x] No anemic domain model → `Order` tiene comportamiento, no solo getters/setters
- [x] Buen manejo de errores → `GlobalExceptionHandler` centraliza la traducción de excepciones
