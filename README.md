# EmpleaRed — Plataforma de Empleo

Aplicación de consola desarrollada en Java para organizar ofertas de empleo por
sectores, áreas, cargos y vacantes, y para representar las relaciones entre
candidatos, competencias y vacantes mediante un **árbol general** y un **grafo
dirigido con listas de adyacencia**.

Este proyecto corresponde al **Caso 19** de la asignatura **Estructura de
Datos**. No utiliza librerías externas de árboles ni de grafos: ambas
estructuras se implementaron desde cero.

## Funcionalidades principales

### Catálogo jerárquico (árbol general)

- Jerarquía `Plataforma → Sector → Área → Cargo → Vacante`.
- Inserción validada por tipo de padre e identificador único.
- Búsqueda, modificación y eliminación con política documentada.
- Eliminación en cascada: al borrar un nodo se elimina su subárbol y las
  vacantes afectadas se retiran de la red junto con sus conexiones.
- Consulta de hijos, padre, nivel, altura y ruta desde la raíz.
- Recorridos preorden, postorden y por niveles.
- Representación textual en árbol con conectores ASCII.

### Red de talento (grafo dirigido)

- Vértices: candidato, competencia y vacante.
- Aristas tipadas:
  - `Candidato → Competencia` — `DOMINA` (nivel 1 a 5).
  - `Competencia → Vacante` — `HABILITA` (nivel 1 a 5).
  - `Candidato → Vacante` — `POSTULA`.
  - `Candidato → Candidato` — `RECOMIENDA`.
- Listas de adyacencia con `Map<Vertice, List<Arista>>` y un índice por ID.
- Alta y baja de vértices y aristas, consulta de vecinos, conexión directa y
  grados de entrada, salida y total.
- BFS con cola FIFO, niveles de distancia y reconstrucción de caminos.
- DFS recursivo con orden de visita y profundidad.
- Ruta más corta entre dos vértices a partir de BFS.
- Detección de ciclos de recomendación con DFS de colores.
- Cálculo de compatibilidad candidato-vacante.

### Integración árbol-grafo

Una misma instancia de `Vacante` pertenece al árbol y al grafo. Al registrar
una vacante en el catálogo se agrega automáticamente como vértice de la red;
al modificar sus datos, el cambio se refleja en ambas estructuras; al eliminar
un subárbol, las vacantes y conexiones correspondientes se retiran de la red.
La operación `validarIntegracion()` comprueba que las vacantes del árbol y del
grafo coincidan.

## Datos de demostración

| Indicador | Valor |
|---|---:|
| Nodos del árbol | 35 |
| Niveles (raíz = nivel 0) | 5 |
| Altura (aristas) | 4 |
| Hojas (vacantes) | 12 |
| Vértices del grafo | 38 |
| Aristas del grafo | 80 |
| Candidatos | 11 |
| Competencias | 15 |
| Vacantes en la red | 12 |
| Relaciones `DOMINA` | 35 |
| Relaciones `HABILITA` | 26 |
| Relaciones `POSTULA` | 13 |
| Relaciones `RECOMIENDA` | 6 |

Los datos incluyen un candidato aislado (`CAN-011`), un ciclo de
recomendaciones (`CAN-001 → CAN-002 → CAN-003 → CAN-004 → CAN-001`), rutas de
más de dos aristas y un par de vértices sin camino dirigido.

## Requisitos

- JDK 17 o superior (`javac` y `java`).
- Windows para los scripts `.bat` (el código Java es multiplataforma).
- No se requieren Maven, Gradle ni librerías externas.

Si el JDK no está en el `PATH`, configure `JAVA_HOME` antes de ejecutar los
scripts:

```bat
set JAVA_HOME=C:\ruta\al\jdk-21
```

## Compilación y ejecución

```bat
compilar.bat       :: compila las clases en out\
ejecutar.bat       :: abre el menú interactivo
probar.bat         :: compila y ejecuta las 68 verificaciones
exportar.bat       :: genera los diagramas SVG en docs\
generar-informe.bat :: exporta diagramas y genera el PDF del informe
```

También se puede compilar y ejecutar manualmente:

```bat
javac --release 17 -encoding UTF-8 -d out (archivos .java de src\main\java)
java -cp out com.empleared.Main
```

Opciones de línea de comandos:

```text
--sin-pausas   ejecuta el menú sin pausas (útil para pruebas con entrada redirigida)
--exportar     genera los diagramas SVG y el fragmento de datos del informe
--ayuda         muestra la ayuda
```

## Menú

| Opción | Acción |
|---:|---|
| 1 | Ver catálogo jerárquico |
| 2 | Registrar sector, área, cargo o vacante |
| 3 | Buscar elemento del catálogo |
| 4 | Modificar elemento del catálogo |
| 5 | Eliminar elemento y su subárbol |
| 6 | Consultar hijos, padre, nivel y altura |
| 7 | Recorridos del árbol |
| 8 | Ver red de talento y adyacencias |
| 9 | Registrar candidato o competencia |
| 10 | Crear conexión laboral |
| 11 | Eliminar conexión |
| 12 | Consultar conexiones y grado |
| 13 | Ejecutar BFS |
| 14 | Ejecutar DFS |
| 15 | Buscar ruta más corta |
| 16 | Calcular compatibilidad con una vacante |
| 17 | Detectar ciclos de recomendación |
| 18 | Mostrar información completa del sistema |
| 0 | Salir |

Todas las opciones usan vocabulario del dominio; no se habla de "nodo" o
"arista" sin contexto.

## Estructura del proyecto

```text
plataforma-empleo/
├── src/main/java/com/empleared/
│   ├── Main.java
│   ├── dominio/        Entidades del negocio e interfaces comunes
│   ├── arbol/          Árbol general, nodo y recorridos
│   ├── grafo/          Grafo dirigido, aristas y resultados de recorrido
│   ├── servicio/       Lógica de integración, datos demo y validaciones
│   ├── consola/        Menú contextual y utilidades de entrada/salida
│   └── reporte/        Exportación de diagramas SVG y datos del informe
├── src/test/java/com/empleared/pruebas/
│   └── PruebasSistema.java
├── docs/               Diagramas SVG, informe HTML y PDF
├── compilar.bat
├── ejecutar.bat
├── probar.bat
├── exportar.bat
└── generar-informe.bat
```

## Pruebas

`PruebasSistema` es un arnés de verificación sin dependencias externas. Cubre
operaciones del árbol, del grafo, BFS/DFS, rutas, ciclos, compatibilidad,
integración y casos de error. Resultado actual:

```text
RESULTADO: 68/68 verificaciones correctas; fallos: 0
```

## Informe y evidencias

- Informe PDF: [`docs/Informe-EmpleaRed.pdf`](docs/Informe-EmpleaRed.pdf)
- Diagramas generados desde la aplicación: [`docs/`](docs/)
- Repositorio: <https://github.com/JuanJoPV01/empleared-plataforma-empleo>
- Video de sustentación: <https://drive.google.com/file/d/1t00hlOX4mZb_QVPExpybxhnfLHn2y7bf/view?usp=sharing>

## Autor

- **Juan Jose Puello Valdez** — código 7502510043
- Programa: Ingeniería de Software
- Universidad de Cartagena
- Asignatura: Estructura de Datos
- Caso 19: Plataforma de Empleo
