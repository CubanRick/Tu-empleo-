package com.tuempleo.app

enum class TipoPublicacion(val titulo: String) {
    BUSCO_TRABAJO("Busco Trabajo"),
    OFREZCO_EMPLEO("Busco Personal")
}

enum class ModalidadTrabajo(val etiqueta: String) {
    TODOS("Todas"),
    FIJO("Trabajo Fijo"),
    TEMPORAL("Temporal"),
    POR_PROYECTO("Pago por Proyecto / Ajuste")
}

enum class JornadaLaboral(val etiqueta: String) {
    COMPLETA("Tiempo Completo"),
    MEDIA("Medio Tiempo"),
    TURNOS("Por Turnos / Rotativo"),
    FLEXIBLE("Horario Flexible")
}

val MUNICIPIOS_VILLA_CLARA = listOf(
    "Todos los municipios",
    "Santa Clara",
    "Caibarién",
    "Camajuaní",
    "Cifuentes",
    "Corralillo",
    "Encrucijada",
    "Manicaragua",
    "Placetas",
    "Quemado de Güines",
    "Ranchuelo",
    "Remedios",
    "Sagua la Grande",
    "Santo Domingo"
)

val CATEGORIAS_EMPLEO = listOf(
    "Todas",
    "Gastronomía y Cocina",
    "Construcción y Albañilería",
    "Mecánica y Transporte",
    "Informática y Diseño",
    "Ventas y Dependiente",
    "Limpieza y Doméstico",
    "Electricidad y Plomería",
    "Agricultura y Campo",
    "Administración y Contabilidad",
    "Otros Oficios"
)

data class PublicacionEmpleo(
    val id: Int,
    val tipo: TipoPublicacion,
    val tituloPuesto: String,
    val categoria: String,
    val modalidad: ModalidadTrabajo,
    val jornada: JornadaLaboral,
    val municipio: String,
    val direccionExacta: String,
    val salarioOPrecio: String,
    val moneda: String,
    val experienciaRequerida: String,
    val beneficiosOHerramientas: String,
    val descripcionDetallada: String,
    val nombreContacto: String,
    val telefonoWhatsApp: String,
    val horarioContacto: String
)

fun obtenerPublicacionesIniciales(): List<PublicacionEmpleo> = listOf(
    PublicacionEmpleo(
        id = 1,
        tipo = TipoPublicacion.OFREZCO_EMPLEO,
        tituloPuesto = "Cocinero / Chef con experiencia",
        categoria = "Gastronomía y Cocina",
        modalidad = ModalidadTrabajo.FIJO,
        jornada = JornadaLaboral.TURNOS,
        municipio = "Santa Clara",
        direccionExacta = "Calle Independencia e/ Maceo y Unión, Centro",
        salarioOPrecio = "35,000 + propinas",
        moneda = "CUP",
        experienciaRequerida = "Mínimo 1 año en cocina criolla e internacional",
        beneficiosOHerramientas = "Incluye almuerzo, comida y transporte nocturno",
        descripcionDetallada = "Se busca cocinero responsable y rápido para turno tarde-noche en restaurante privado.",
        nombreContacto = "Carlos M. (Administración)",
        telefonoWhatsApp = "+53 52345678",
        horarioContacto = "9:00 AM - 5:00 PM"
    ),
    PublicacionEmpleo(
        id = 2,
        tipo = TipoPublicacion.OFREZCO_EMPLEO,
        tituloPuesto = "Albañil y ayudante para impermeabilizar placa",
        categoria = "Construcción y Albañilería",
        modalidad = ModalidadTrabajo.POR_PROYECTO,
        jornada = JornadaLaboral.COMPLETA,
        municipio = "Santa Clara",
        direccionExacta = "Reparto Vigía Sur, cerca del Hospital Nuevo",
        salarioOPrecio = "18,000 por el trabajo completo",
        moneda = "CUP",
        experienciaRequerida = "Experiencia demostrada en mezclas y finos",
        beneficiosOHerramientas = "Materiales en obra, se garantiza merienda y almuerzo",
        descripcionDetallada = "Necesito arreglar filtraciones y dar fino en placa de 60m². Pago al terminar o por avance.",
        nombreContacto = "Yosvani",
        telefonoWhatsApp = "+53 58901234",
        horarioContacto = "Cualquier hora"
    ),
    PublicacionEmpleo(
        id = 3,
        tipo = TipoPublicacion.BUSCO_TRABAJO,
        tituloPuesto = "Técnico en Reparación de PC, Laptops y Redes",
        categoria = "Informática y Diseño",
        modalidad = ModalidadTrabajo.POR_PROYECTO,
        jornada = JornadaLaboral.FLEXIBLE,
        municipio = "Santa Clara",
        direccionExacta = "Reparto Escambray (Voy a domicilio en todo Santa Clara)",
        salarioOPrecio = "Desde 1,500 según el servicio",
        moneda = "CUP",
        experienciaRequerida = "5 años reparando hardware, instalación de Windows y redes WiFi",
        beneficiosOHerramientas = "Dispongo de herramientas propias y movilidad",
        descripcionDetallada = "Mantenimiento preventivo, cambio de pasta térmica, diagnóstico de placas base y configuración de antenas.",
        nombreContacto = "Miguel R.",
        telefonoWhatsApp = "+53 54112233",
        horarioContacto = "8:00 AM - 8:00 PM"
    ),
    PublicacionEmpleo(
        id = 4,
        tipo = TipoPublicacion.BUSCO_TRABAJO,
        tituloPuesto = "Dependienta / Cajera para Mipyme o Cafetería",
        categoria = "Ventas y Dependiente",
        modalidad = ModalidadTrabajo.FIJO,
        jornada = JornadaLaboral.COMPLETA,
        municipio = "Placetas",
        direccionExacta = "Zona Centro, Placetas",
        salarioOPrecio = "22,000 mensual",
        moneda = "CUP",
        experienciaRequerida = "2 años en atención al cliente y manejo de caja",
        beneficiosOHerramientas = "Buena presencia, dominio de cálculo rápido y control de inventario",
        descripcionDetallada = "Busco empleo estable en tienda, cafetería o punto de venta. Disponibilidad inmediata.",
        nombreContacto = "Laura Pérez",
        telefonoWhatsApp = "+53 53445566",
        horarioContacto = "10:00 AM - 6:00 PM"
    )
)
