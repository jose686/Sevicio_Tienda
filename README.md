# 🛒 Servicio Tienda - Kapitán Kernel

> **El motor de E-Commerce de Kapitán Kernel**

## 📖 Descripción del Módulo

**Servicio Tienda** es el núcleo de e-commerce de la plataforma Kapitán Kernel. Este microservicio especializado está encargado íntegramente de la **gestión del catálogo de productos**, el **control de inventario** y el **procesamiento de pedidos y carritos de compra**. Proporciona todas las interfaces necesarias para administrar la oferta de productos y concretar las ventas de forma eficiente y segura.

---

## 🏗️ Arquitectura Estrictamente Modular

> [!IMPORTANT]
> **Aislamiento Total:** La lógica de la tienda opera de forma completamente aislada como una librería independiente. **No existe ningún acoplamiento con el sistema de publicaciones del blog.** Esta decisión de diseño garantiza una escalabilidad pura del e-commerce, permitiendo que las cargas de tráfico en las ventas no afecten al rendimiento de lectura de contenido, y viceversa.

---

## 🛠️ Stack y Dependencias

Extraídas del `pom.xml`, las tecnologías clave que sustentan este servicio son:

- **Framework Principal:** Spring Boot (v3.x / WebMvc)
- **Persistencia de Datos:** Spring Data JPA con controlador para **MySQL** (`mysql-connector-j`)
- **Seguridad y Autenticación:** Spring Security
- **Gestión de Identidad:** JWT (`jjwt-api`, `jjwt-impl`, `jjwt-jackson` v0.12.5) para la validación estricta de usuarios y permisos en la creación de pedidos.
- **Validación:** Spring Boot Starter Validation
- **Utilidades:** Lombok (para reducir el código boilerplate en Entidades y DTOs)

---

## 🗺️ Mapa de Endpoints / Rutas

A continuación, se detalla el registro de endpoints expuestos por los controladores del módulo:

| Método HTTP | Ruta / Endpoint                  | Propósito |
| :--- | :--- | :--- |
| **GET** | `/api/ping` | Verificación de salud y conectividad pública del servicio. |
| **GET** | `/api/secure` | Verificación de estado para endpoints protegidos con token. |
| **GET** | `/api/producto` | Obtener el catálogo completo de productos disponibles. |
| **POST** | `/api/producto/guardar` | Registrar un nuevo producto o actualizar uno existente. |
| **POST** | `/api/producto/ejecutar` | Ejecutar operaciones o procesos por lotes sobre productos. |
| **DELETE** | `/api/producto/eliminar/{id}` | Eliminar un producto específico del catálogo usando su ID. |
| **GET** | `/api/categorias` | Listar todas las categorías de la tienda. |
| **POST** | `/api/categorias/guardar` | Crear una nueva categoría o actualizar una existente. |
| **DELETE** | `/api/categorias/eliminar/{id}`| Eliminar una categoría del sistema. |

---

## 🧪 Estrategia de Tests (WebMvcTest & Mockito)

Nuestra suite de pruebas (`src/test/java`) está diseñada para proteger las transacciones y listados de manera rápida y segura:

- **Controladores Aislados (`@WebMvcTest`):** Se utiliza esta anotación para levantar únicamente la capa web en las pruebas de los endpoints de ventas, lo que reduce los tiempos de ejecución drásticamente al no cargar el contexto completo de Spring.
- **Inyección de Mocks (Mockito):** Se inyectan *mocks* de las clases de Servicio (ej. `ProductoServiceImpl`, `CategoriaServiceImpl`, `JwtService`) aislando por completo la capa de persistencia. Esto garantiza que las pruebas verifiquen la pura lógica de negocio y las respuestas HTTP sin depender del estado o de la conexión a la base de datos MySQL.

---

## 🚀 Instrucciones de Ejecución

Para levantar este módulo en tu entorno local o ejecutar su batería de pruebas, utiliza los siguientes comandos de Maven desde la raíz del proyecto (`servicio-tienda`):

### Iniciar el Servicio
```bash
# Arranca la aplicación utilizando el wrapper de Maven
./mvnw spring-boot:run
```

### Ejecutar la Suite de Pruebas
```bash
# Ejecuta todas las pruebas unitarias y de integración
./mvnw test
```
