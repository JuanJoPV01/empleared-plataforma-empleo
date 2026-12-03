package com.empleared.servicio;

import com.empleared.dominio.Area;
import com.empleared.dominio.Candidato;
import com.empleared.dominio.Cargo;
import com.empleared.dominio.Competencia;
import com.empleared.dominio.Sector;
import com.empleared.dominio.TipoRelacion;
import com.empleared.dominio.Vacante;
import com.empleared.dominio.Vertice;

/**
 * Datos de demostración de EmpleaRed.
 *
 * El catálogo tiene 35 nodos y cinco niveles (plataforma, sector, área, cargo
 * y vacante). La red tiene 38 vértices y 80 aristas, con rutas alternativas,
 * un ciclo de recomendaciones, un candidato aislado y conexiones inexistentes.
 * Estos datos permiten ejecutar todas las pruebas exigidas por la actividad.
 */
public final class DatosDemo {

    private DatosDemo() {
    }

    public static SistemaEmpleo crearSistemaCompleto() {
        SistemaEmpleo sistema = new SistemaEmpleo();
        cargar(sistema);
        return sistema;
    }

    public static void cargar(SistemaEmpleo sistema) {
        if (sistema == null) {
            throw new IllegalArgumentException("El sistema es obligatorio.");
        }
        sistema.inicializarCatalogo();

        // ------------------------------------------------------------------
        // Catálogo jerárquico: plataforma -> sector -> área -> cargo -> vacante
        // ------------------------------------------------------------------
        Sector tecnologia = sistema.registrarSector(SistemaEmpleo.ID_RAIZ,
                "SEC-TI", "Tecnología",
                "Sector de software, datos e infraestructura digital.");

        Area desarrollo = sistema.registrarArea(tecnologia.getId(),
                "ARE-TI-DES", "Desarrollo de Software",
                "Construcción y mantenimiento de aplicaciones.");
        Cargo backend = sistema.registrarCargo(desarrollo.getId(),
                "CAR-TI-BACK", "Desarrollador Backend",
                "Roles de servicios, APIs y lógica de negocio.");
        Vacante v1 = sistema.registrarVacante(backend.getId(), "VAC-001",
                "Desarrollador Java Senior",
                "Diseño de servicios REST con Java y Spring Boot.",
                8_500_000, "Híbrida", 5);
        Vacante v2 = sistema.registrarVacante(backend.getId(), "VAC-002",
                "Desarrollador Full Stack",
                "Aplicaciones web con Java, Spring Boot y SQL.",
                7_200_000, "Remota", 3);

        Cargo datos = sistema.registrarCargo(desarrollo.getId(),
                "CAR-TI-DATOS", "Ingeniero de Datos",
                "Procesamiento, limpieza y análisis de datos.");
        Vacante v3 = sistema.registrarVacante(datos.getId(), "VAC-003",
                "Ingeniero de Datos",
                "Modelos de datos y análisis con Python y SQL.",
                8_000_000, "Híbrida", 4);

        Area ciberseguridad = sistema.registrarArea(tecnologia.getId(),
                "ARE-TI-CIBER", "Ciberseguridad",
                "Protección de sistemas, redes y aplicaciones.");
        Cargo soc = sistema.registrarCargo(ciberseguridad.getId(),
                "CAR-TI-SOC", "Analista SOC",
                "Monitoreo y respuesta a incidentes de seguridad.");
        Vacante v4 = sistema.registrarVacante(soc.getId(), "VAC-004",
                "Analista SOC N2",
                "Análisis de eventos y respuesta a incidentes.",
                6_800_000, "Presencial", 3);
        Cargo pentester = sistema.registrarCargo(ciberseguridad.getId(),
                "CAR-TI-PENTEST", "Pentester",
                "Pruebas de penetración y seguridad ofensiva.");
        Vacante v5 = sistema.registrarVacante(pentester.getId(), "VAC-005",
                "Pentester Web",
                "Evaluación de vulnerabilidades en aplicaciones web.",
                7_500_000, "Remota", 3);

        Sector salud = sistema.registrarSector(SistemaEmpleo.ID_RAIZ,
                "SEC-SAL", "Salud",
                "Servicios de atención y cuidado de la salud.");
        Area enfermeria = sistema.registrarArea(salud.getId(),
                "ARE-SAL-ENF", "Enfermería",
                "Cuidado asistencial de pacientes.");
        Cargo enfermero = sistema.registrarCargo(enfermeria.getId(),
                "CAR-SAL-ENF", "Enfermero Asistencial",
                "Atención de pacientes en unidades especializadas.");
        Vacante v6 = sistema.registrarVacante(enfermero.getId(), "VAC-006",
                "Enfermero UCI",
                "Cuidado crítico en unidad de cuidados intensivos.",
                4_200_000, "Presencial", 2);

        Area medicina = sistema.registrarArea(salud.getId(),
                "ARE-SAL-MED", "Medicina",
                "Atención médica general y especializada.");
        Cargo medico = sistema.registrarCargo(medicina.getId(),
                "CAR-SAL-MED", "Médico General",
                "Valoración y atención de pacientes.");
        Vacante v7 = sistema.registrarVacante(medico.getId(), "VAC-007",
                "Médico General Urgencias",
                "Atención inicial de urgencias hospitalarias.",
                9_000_000, "Presencial", 3);

        Sector finanzas = sistema.registrarSector(SistemaEmpleo.ID_RAIZ,
                "SEC-FIN", "Finanzas",
                "Gestión financiera, riesgo y control.");
        Area riesgo = sistema.registrarArea(finanzas.getId(),
                "ARE-FIN-RIESGO", "Riesgo",
                "Identificación y medición de riesgos financieros.");
        Cargo analistaRiesgo = sistema.registrarCargo(riesgo.getId(),
                "CAR-FIN-RIESGO", "Analista de Riesgo",
                "Modelos de riesgo y seguimiento de cartera.");
        Vacante v8 = sistema.registrarVacante(analistaRiesgo.getId(), "VAC-008",
                "Analista de Riesgo Crediticio",
                "Evaluación de riesgo de crédito y reportes.",
                6_500_000, "Híbrida", 3);

        Area auditoria = sistema.registrarArea(finanzas.getId(),
                "ARE-FIN-AUD", "Auditoría",
                "Control interno y cumplimiento.");
        Cargo auditor = sistema.registrarCargo(auditoria.getId(),
                "CAR-FIN-AUD", "Auditor Interno",
                "Revisión de procesos y controles internos.");
        Vacante v9 = sistema.registrarVacante(auditor.getId(), "VAC-009",
                "Auditor Interno Senior",
                "Auditoría de procesos financieros y operativos.",
                7_000_000, "Híbrida", 5);

        Sector educacion = sistema.registrarSector(SistemaEmpleo.ID_RAIZ,
                "SEC-EDU", "Educación",
                "Docencia, formación y coordinación académica.");
        Area docencia = sistema.registrarArea(educacion.getId(),
                "ARE-EDU-DOC", "Docencia",
                "Enseñanza en educación media y superior.");
        Cargo docente = sistema.registrarCargo(docencia.getId(),
                "CAR-EDU-DOC", "Docente",
                "Orientación de procesos de aprendizaje.");
        Vacante v10 = sistema.registrarVacante(docente.getId(), "VAC-010",
                "Docente de Matemáticas",
                "Enseñanza de matemáticas en educación superior.",
                4_500_000, "Presencial", 2);
        Vacante v11 = sistema.registrarVacante(docente.getId(), "VAC-011",
                "Docente de Física",
                "Enseñanza de física y laboratorios.",
                4_500_000, "Presencial", 2);

        Area coordinacion = sistema.registrarArea(educacion.getId(),
                "ARE-EDU-COORD", "Coordinación Académica",
                "Gestión de programas y equipos docentes.");
        Cargo coordinador = sistema.registrarCargo(coordinacion.getId(),
                "CAR-EDU-COORD", "Coordinador Académico",
                "Planeación y liderazgo de programas académicos.");
        Vacante v12 = sistema.registrarVacante(coordinador.getId(), "VAC-012",
                "Coordinador Académico",
                "Dirección de programas y acompañamiento docente.",
                5_800_000, "Híbrida", 4);

        // ------------------------------------------------------------------
        // Vértices de la red: candidatos y competencias
        // ------------------------------------------------------------------
        Candidato c1 = new Candidato("CAN-001", "Ana Torres",
                "ana.torres@example.com", "Bogotá", 6);
        Candidato c2 = new Candidato("CAN-002", "Carlos Méndez",
                "carlos.mendez@example.com", "Medellín", 4);
        Candidato c3 = new Candidato("CAN-003", "Laura Gómez",
                "laura.gomez@example.com", "Cali", 3);
        Candidato c4 = new Candidato("CAN-004", "Diego Ramírez",
                "diego.ramirez@example.com", "Bogotá", 5);
        Candidato c5 = new Candidato("CAN-005", "Sofía Herrera",
                "sofia.herrera@example.com", "Barranquilla", 2);
        Candidato c6 = new Candidato("CAN-006", "Miguel Castro",
                "miguel.castro@example.com", "Cartagena", 7);
        Candidato c7 = new Candidato("CAN-007", "Valentina Ríos",
                "valentina.rios@example.com", "Pereira", 4);
        Candidato c8 = new Candidato("CAN-008", "Andrés Peña",
                "andres.pena@example.com", "Bogotá", 6);
        Candidato c9 = new Candidato("CAN-009", "Camila Duarte",
                "camila.duarte@example.com", "Tunja", 5);
        Candidato c10 = new Candidato("CAN-010", "Julián Ospina",
                "julian.ospina@example.com", "Manizales", 4);
        Candidato c11 = new Candidato("CAN-011", "Tomás Isaza",
                "tomas.isaza@example.com", "Pasto", 1);

        sistema.agregarCandidato(c1);
        sistema.agregarCandidato(c2);
        sistema.agregarCandidato(c3);
        sistema.agregarCandidato(c4);
        sistema.agregarCandidato(c5);
        sistema.agregarCandidato(c6);
        sistema.agregarCandidato(c7);
        sistema.agregarCandidato(c8);
        sistema.agregarCandidato(c9);
        sistema.agregarCandidato(c10);
        sistema.agregarCandidato(c11);

        Competencia java = new Competencia("COM-001", "Java", "Tecnología");
        Competencia spring = new Competencia("COM-002", "Spring Boot", "Tecnología");
        Competencia sql = new Competencia("COM-003", "SQL", "Bases de datos");
        Competencia python = new Competencia("COM-004", "Python", "Tecnología");
        Competencia analisis = new Competencia("COM-005", "Análisis de datos", "Datos");
        Competencia ciber = new Competencia("COM-006", "Ciberseguridad", "Seguridad");
        Competencia enfermeriaUci = new Competencia("COM-007", "Enfermería UCI", "Salud");
        Competencia competenciaMedicina = new Competencia("COM-008", "Medicina de urgencias", "Salud");
        Competencia competenciaRiesgo = new Competencia("COM-009", "Gestión de riesgo", "Finanzas");
        Competencia competenciaAuditoria = new Competencia("COM-010", "Auditoría", "Finanzas");
        Competencia competenciaDocencia = new Competencia("COM-011", "Docencia", "Educación");
        Competencia matematicas = new Competencia("COM-012", "Matemáticas", "Educación");
        Competencia fisica = new Competencia("COM-013", "Física", "Educación");
        Competencia liderazgo = new Competencia("COM-014", "Liderazgo", "Habilidades blandas");
        Competencia comunicacion = new Competencia("COM-015", "Comunicación", "Habilidades blandas");

        sistema.agregarCompetencia(java);
        sistema.agregarCompetencia(spring);
        sistema.agregarCompetencia(sql);
        sistema.agregarCompetencia(python);
        sistema.agregarCompetencia(analisis);
        sistema.agregarCompetencia(ciber);
        sistema.agregarCompetencia(enfermeriaUci);
        sistema.agregarCompetencia(competenciaMedicina);
        sistema.agregarCompetencia(competenciaRiesgo);
        sistema.agregarCompetencia(competenciaAuditoria);
        sistema.agregarCompetencia(competenciaDocencia);
        sistema.agregarCompetencia(matematicas);
        sistema.agregarCompetencia(fisica);
        sistema.agregarCompetencia(liderazgo);
        sistema.agregarCompetencia(comunicacion);

        // ------------------------------------------------------------------
        // Relaciones candidato -> competencia (el candidato domina)
        // ------------------------------------------------------------------
        conectar(sistema, c1, java, TipoRelacion.DOMINA, 5);
        conectar(sistema, c1, spring, TipoRelacion.DOMINA, 4);
        conectar(sistema, c1, sql, TipoRelacion.DOMINA, 4);
        conectar(sistema, c1, comunicacion, TipoRelacion.DOMINA, 4);

        conectar(sistema, c2, java, TipoRelacion.DOMINA, 4);
        conectar(sistema, c2, sql, TipoRelacion.DOMINA, 5);
        conectar(sistema, c2, python, TipoRelacion.DOMINA, 3);
        conectar(sistema, c2, comunicacion, TipoRelacion.DOMINA, 4);

        conectar(sistema, c3, python, TipoRelacion.DOMINA, 5);
        conectar(sistema, c3, analisis, TipoRelacion.DOMINA, 4);
        conectar(sistema, c3, sql, TipoRelacion.DOMINA, 4);
        conectar(sistema, c3, comunicacion, TipoRelacion.DOMINA, 5);

        conectar(sistema, c4, ciber, TipoRelacion.DOMINA, 5);
        conectar(sistema, c4, python, TipoRelacion.DOMINA, 4);
        conectar(sistema, c4, sql, TipoRelacion.DOMINA, 3);

        conectar(sistema, c5, ciber, TipoRelacion.DOMINA, 3);
        conectar(sistema, c5, java, TipoRelacion.DOMINA, 3);
        conectar(sistema, c5, sql, TipoRelacion.DOMINA, 4);
        conectar(sistema, c5, comunicacion, TipoRelacion.DOMINA, 4);

        conectar(sistema, c6, enfermeriaUci, TipoRelacion.DOMINA, 5);
        conectar(sistema, c6, comunicacion, TipoRelacion.DOMINA, 5);

        conectar(sistema, c7, competenciaMedicina, TipoRelacion.DOMINA, 5);
        conectar(sistema, c7, comunicacion, TipoRelacion.DOMINA, 4);

        conectar(sistema, c8, competenciaRiesgo, TipoRelacion.DOMINA, 4);
        conectar(sistema, c8, competenciaAuditoria, TipoRelacion.DOMINA, 3);
        conectar(sistema, c8, sql, TipoRelacion.DOMINA, 4);
        conectar(sistema, c8, comunicacion, TipoRelacion.DOMINA, 4);

        conectar(sistema, c9, competenciaDocencia, TipoRelacion.DOMINA, 5);
        conectar(sistema, c9, matematicas, TipoRelacion.DOMINA, 4);
        conectar(sistema, c9, fisica, TipoRelacion.DOMINA, 3);
        conectar(sistema, c9, comunicacion, TipoRelacion.DOMINA, 5);

        conectar(sistema, c10, competenciaDocencia, TipoRelacion.DOMINA, 4);
        conectar(sistema, c10, matematicas, TipoRelacion.DOMINA, 3);
        conectar(sistema, c10, fisica, TipoRelacion.DOMINA, 4);
        conectar(sistema, c10, liderazgo, TipoRelacion.DOMINA, 4);

        // El candidato CAN-011 queda aislado a propósito: sirve para probar
        // grados cero y recorridos que no lo alcanzan.

        // ------------------------------------------------------------------
        // Relaciones competencia -> vacante (la competencia habilita)
        // ------------------------------------------------------------------
        conectar(sistema, java, v1, TipoRelacion.HABILITA, 5);
        conectar(sistema, spring, v1, TipoRelacion.HABILITA, 3);
        conectar(sistema, sql, v1, TipoRelacion.HABILITA, 4);

        conectar(sistema, java, v2, TipoRelacion.HABILITA, 4);
        conectar(sistema, spring, v2, TipoRelacion.HABILITA, 3);
        conectar(sistema, sql, v2, TipoRelacion.HABILITA, 4);

        conectar(sistema, python, v3, TipoRelacion.HABILITA, 5);
        conectar(sistema, sql, v3, TipoRelacion.HABILITA, 4);
        conectar(sistema, analisis, v3, TipoRelacion.HABILITA, 4);

        conectar(sistema, ciber, v4, TipoRelacion.HABILITA, 4);
        conectar(sistema, python, v4, TipoRelacion.HABILITA, 3);
        conectar(sistema, sql, v4, TipoRelacion.HABILITA, 3);

        conectar(sistema, ciber, v5, TipoRelacion.HABILITA, 4);
        conectar(sistema, python, v5, TipoRelacion.HABILITA, 4);

        conectar(sistema, enfermeriaUci, v6, TipoRelacion.HABILITA, 5);
        conectar(sistema, competenciaMedicina, v7, TipoRelacion.HABILITA, 5);

        conectar(sistema, competenciaRiesgo, v8, TipoRelacion.HABILITA, 4);
        conectar(sistema, sql, v8, TipoRelacion.HABILITA, 3);

        conectar(sistema, competenciaAuditoria, v9, TipoRelacion.HABILITA, 4);
        conectar(sistema, sql, v9, TipoRelacion.HABILITA, 3);

        conectar(sistema, competenciaDocencia, v10, TipoRelacion.HABILITA, 5);
        conectar(sistema, matematicas, v10, TipoRelacion.HABILITA, 4);

        conectar(sistema, competenciaDocencia, v11, TipoRelacion.HABILITA, 4);
        conectar(sistema, fisica, v11, TipoRelacion.HABILITA, 4);

        conectar(sistema, competenciaDocencia, v12, TipoRelacion.HABILITA, 4);
        conectar(sistema, liderazgo, v12, TipoRelacion.HABILITA, 4);

        // ------------------------------------------------------------------
        // Postulaciones candidato -> vacante
        // ------------------------------------------------------------------
        conectar(sistema, c1, v1, TipoRelacion.POSTULA, 0);
        conectar(sistema, c1, v2, TipoRelacion.POSTULA, 0);
        conectar(sistema, c2, v2, TipoRelacion.POSTULA, 0);
        conectar(sistema, c3, v3, TipoRelacion.POSTULA, 0);
        conectar(sistema, c4, v4, TipoRelacion.POSTULA, 0);
        conectar(sistema, c5, v5, TipoRelacion.POSTULA, 0);
        conectar(sistema, c6, v6, TipoRelacion.POSTULA, 0);
        conectar(sistema, c7, v7, TipoRelacion.POSTULA, 0);
        conectar(sistema, c8, v8, TipoRelacion.POSTULA, 0);
        conectar(sistema, c8, v9, TipoRelacion.POSTULA, 0);
        conectar(sistema, c9, v10, TipoRelacion.POSTULA, 0);
        conectar(sistema, c9, v11, TipoRelacion.POSTULA, 0);
        conectar(sistema, c10, v12, TipoRelacion.POSTULA, 0);

        // ------------------------------------------------------------------
        // Recomendaciones candidato -> candidato.
        // CAN-001 -> CAN-002 -> CAN-003 -> CAN-004 -> CAN-001 forma un ciclo
        // que se usa para probar la detección de ciclos.
        // ------------------------------------------------------------------
        conectar(sistema, c1, c2, TipoRelacion.RECOMIENDA, 0);
        conectar(sistema, c2, c3, TipoRelacion.RECOMIENDA, 0);
        conectar(sistema, c3, c4, TipoRelacion.RECOMIENDA, 0);
        conectar(sistema, c4, c1, TipoRelacion.RECOMIENDA, 0);
        conectar(sistema, c8, c3, TipoRelacion.RECOMIENDA, 0);
        conectar(sistema, c9, c10, TipoRelacion.RECOMIENDA, 0);
    }

    private static void conectar(SistemaEmpleo sistema,
                                 Vertice origen,
                                 Vertice destino,
                                 TipoRelacion tipo,
                                 int nivel) {
        sistema.crearConexion(origen.getId(), destino.getId(), tipo, nivel);
    }
}
