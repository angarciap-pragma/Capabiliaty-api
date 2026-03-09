# capability-api

Microservicio para registrar capacidades del bootcamp y asociarles tecnologias.

## Historia de Usuario 2

**Como** admin  
**Necesito** registrar capacidades  
**Para** agrupar tecnologias por rol/capacidad del bootcamp.

## Reglas de negocio

1. Cada capacidad tiene 3 campos: `id`, `name`, `description`.
2. El nombre de la capacidad no se puede repetir (sin diferencia entre mayusculas/minusculas).
3. Todas las capacidades deben tener descripcion.
4. El nombre tiene maximo 50 caracteres.
5. La descripcion tiene maximo 90 caracteres.
6. Una capacidad debe tener minimo 3 tecnologias asociadas.
7. Una capacidad puede tener maximo 20 tecnologias asociadas.
8. Una capacidad no puede tener tecnologias repetidas.

## Endpoint HU2

### Crear capacidad

- **Metodo:** `POST`
- **Ruta:** `/api/v1/capabilities`
- **HTTP success:** `201 Created`

#### Request

```json
{
  "name": "Backend",
  "description": "Capacidad para desarrollo backend",
  "technologyIds": [1, 2, 3]
}
```

#### Response (201)

```json
{
  "id": 1,
  "name": "Backend",
  "description": "Capacidad para desarrollo backend",
  "technologyIds": [1, 2, 3]
}
```

### Listar capacidades (HU3)

- **Metodo:** `GET`
- **Ruta:** `/api/v1/capabilities`
- **Query params:**
  - `page` (default `0`)
  - `size` (default `10`)
  - `sortBy` (`name` o `technologyCount`)
  - `direction` (`asc` o `desc`)

Ejemplo:

```bash
curl --location 'http://localhost:8080/api/v1/capabilities?page=0&size=5&sortBy=technologyCount&direction=desc'
```
