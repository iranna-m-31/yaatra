# Entity schema conventions (mitsogo-style + JSON:API wire)

HTTP bodies remain JSON:API (`data` / `attributes` / `relationships`). Entity YAML files describe **domain mapping** and **operation dispatch**.

| Extension | Location | Purpose |
|-----------|----------|---------|
| `x-entity` | Entity root | Java class name (`Sensor`, `Policy`) |
| `x-resource-type` | Entity root | JSON:API `data.type` (`sensors`, `policies`) |
| `x-field` | Property | Domain path (`/Sensor/hostName`); last segment = Java field |
| `@id` | Property | Maps to JSON:API `data.id` |
| `@sensorGroups` | Property | Relationship; wire name = strip `@` (`sensorGroups`) |
| `x-filterable` / `x-sortable` | Root or property | Query metadata |
| `dependentSchemas.$` | Entity root | Operation branches with `x-service` per `$defs/*-request` |
| `x-entity-schema` | Path operation | Entity file ref (`schemas/sensors.yaml`) |
| `x-operation` | Path operation | Selects branch (`add-request`, `find-by-id-request`, …) |

Path `x-operation` replaces path-level `x-service` for REST ops. Atomic paths keep `x-atomic-*` on paths.

## Domain vs wire schemas

| Schema | Location | Purpose |
|--------|----------|---------|
| `$defs/add-request` | Entity YAML (hand-authored) | Domain constraints: `required`, excluded properties (`@members: false`) |
| `$defs/jsonapi-add-request` | Generated at build (`generateWireSchemas`) | Explicit JSON:API wire shape for OpenAPI/Swagger |

The Gradle plugin derives wire schemas from domain root properties + operation `$defs`:

- Non-`@` properties → `data.attributes.{name}`
- `@id` → `data.id` (when required by operation)
- `@members` etc. → `data.relationships.{name}` (unless excluded)
- `add-relationships-request` → `{ "data": [ resource-linkage ] }`

Build pipeline: `validateOpenApi` → `generateWireSchemas` → `convertOpenApiToJson` (patches path `requestBody` refs) → `generateJsonApiSupport`.

Served spec (`openapi.json`) references `schemas/{entity}.yaml#/$defs/jsonapi-{operation}` so Swagger UI shows exact request examples without guessing.
