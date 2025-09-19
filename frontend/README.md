# SURA - Prototipo de Captación Resiliente

Una aplicación web de página única (SPA) desarrollada en React para el registro y gestión de clientes de SURA. Esta aplicación permite a los asesores registrar nuevos clientes y visualizar el estado de sus registros en tiempo real.

## 🚀 Características

- **Registro de Clientes**: Formulario intuitivo para capturar información de nuevos clientes
- **Dashboard en Tiempo Real**: Visualización de clientes con actualización automática cada 5 segundos
- **Estados de Cliente**: Seguimiento de estados (Ingresado, Aprobado, Pendiente Validación, Rechazado)
- **Diseño Responsive**: Interfaz adaptable a diferentes dispositivos
- **Tema SURA**: Colores corporativos azules de SURA

## 🛠 Tecnologías Utilizadas

- **React 18** - Framework de interfaz de usuario
- **Vite** - Herramienta de construcción rápida
- **Zustand** - Gestión de estado simple y eficiente
- **Axios** - Cliente HTTP para peticiones a la API
- **React Router DOM** - Enrutamiento del lado del cliente
- **Tailwind CSS v4** - Framework de CSS utilitario

## 📦 Instalación

1. **Clonar o descargar el proyecto**
   ```bash
   cd frontend
   ```

2. **Instalar dependencias**
   ```bash
   npm install
   ```

3. **Iniciar el servidor de desarrollo**
   ```bash
   npm run dev
   ```

4. **Abrir en el navegador**
   ```
   http://localhost:5173
   ```

## 🏗 Estructura del Proyecto

```
src/
├── components/
│   ├── RegistroCliente.jsx    # Formulario de registro de clientes
│   └── DashboardClientes.jsx  # Dashboard con tabla de clientes
├── store/
│   └── clientStore.js         # Store de Zustand para gestión de estado
├── App.jsx                    # Componente principal con routing
├── main.jsx                   # Punto de entrada de la aplicación
└── index.css                  # Estilos globales y tema de SURA
```

## 🌐 API Integration

La aplicación se conecta a los siguientes endpoints del API Gateway (http://localhost:8080):

### Registro de Cliente
- **URL**: `POST /api/clientes`
- **Payload**:
  ```json
  {
    "nombre": "Juan Pérez",
    "documento": "123456789",
    "email": "juan.perez@email.com",
    "telefono": "3001234567"
  }
  ```
- **Respuesta**: `202 Accepted`

### Consulta de Clientes
- **URL**: `GET /api/reportes/clientes`
- **Respuesta**:
  ```json
  [
    {
      "clienteId": "uuid-123-abc",
      "nombre": "Juan Pérez",
      "documento": "123456789",
      "estado": "Aprobado"
    }
  ]
  ```

## 📱 Funcionalidades

### Página de Registro (/)
- Formulario con validación de campos obligatorios
- Estados de carga durante el envío
- Mensajes de éxito y error
- Navegación al dashboard

### Dashboard (/dashboard)
- Tabla responsive con información de clientes
- Tarjetas de estadísticas por estado
- Actualización automática cada 5 segundos
- Estados visuales con colores distintivos
- Navegación de regreso al formulario

## 🎨 Tema Visual

La aplicación utiliza el esquema de colores corporativo de SURA:
- **Azul Principal**: #2563eb (sura-blue-600)
- **Azul Hover**: #1d4ed8 (sura-blue-700)
- **Azul Claro**: #dbeafe (sura-blue-100)

## 📋 Scripts Disponibles

- `npm run dev` - Inicia el servidor de desarrollo
- `npm run build` - Construye la aplicación para producción
- `npm run preview` - Vista previa de la construcción de producción
- `npm run lint` - Ejecuta el linter de ESLint

## 🔧 Configuración

### Variables de Entorno
La URL base de la API se puede configurar modificando la constante `API_BASE_URL` en `src/store/clientStore.js`:

```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

### Tailwind CSS
El proyecto utiliza Tailwind CSS v4 con colores personalizados definidos en `src/index.css`.

## 🚀 Flujo de Usuario

1. El asesor abre la aplicación en el formulario de registro
2. Completa los datos del cliente (nombre, documento, email, teléfono)
3. Hace clic en "Registrar Cliente"
4. El sistema envía la información al backend y muestra confirmación
5. El asesor navega al dashboard para ver todos los clientes
6. La tabla se actualiza automáticamente mostrando cambios de estado

## 🤝 Contribución

Este es un prototipo desarrollado para demostrar la integración con microservicios backend. Para contribuir:

1. Fork del proyecto
2. Crear una rama para la funcionalidad
3. Hacer commit de los cambios
4. Push a la rama
5. Abrir un Pull Request

## 📄 Licencia

Este proyecto es parte del prototipo de captación resiliente de SURA.
