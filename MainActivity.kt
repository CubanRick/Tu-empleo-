package com.tuempleo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF0D47A1),
                    secondary = Color(0xFF00897B),
                    background = Color(0xFFF4F6F9)
                )
            ) {
                TuEmpleoApp()
            }
        }
    }
}

@Composable
fun TuEmpleoApp() {
    var usuarioLogueado by remember { mutableStateOf<String?>(null) }
    var listaPublicaciones by remember { mutableStateOf(obtenerPublicacionesIniciales()) }

    if (usuarioLogueado == null) {
        PantallaAuth(onLoginExitoso = { nombre -> usuarioLogueado = nombre })
    } else {
        PantallaPrincipal(
            nombreUsuario = usuarioLogueado!!,
            publicaciones = listaPublicaciones,
            onAgregarPublicacion = { nueva ->
                listaPublicaciones = listOf(nueva) + listaPublicaciones
            },
            onCerrarSesion = { usuarioLogueado = null }
        )
    }
}

@Composable
fun PantallaAuth(onLoginExitoso: (String) -> Unit) {
    var esRegistro by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var telefonoOCorreo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var municipioUsuario by remember { mutableStateOf("Santa Clara") }
    var errorMensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6F9))
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Work,
            contentDescription = "Logo",
            tint = Color(0xFF0D47A1),
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Tu Empleo", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
        Text("Villa Clara • Conectando talento y oportunidades", fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (esRegistro) "Crear Cuenta Nueva" else "Iniciar Sesión",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (esRegistro) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre y Apellidos") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SelectorDesplegable(
                        etiqueta = "Municipio (Villa Clara)",
                        opciones = MUNICIPIOS_VILLA_CLARA.drop(1),
                        seleccionado = municipioUsuario,
                        onSeleccionar = { municipioUsuario = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = telefonoOCorreo,
                    onValueChange = { telefonoOCorreo = it },
                    label = { Text("Teléfono (+53...) o Correo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (errorMensaje.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMensaje, color = Color.Red, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (telefonoOCorreo.isBlank() || password.isBlank() || (esRegistro && nombre.isBlank())) {
                            errorMensaje = "Por favor completa todos los campos."
                        } else {
                            val userDisplay = if (nombre.isNotBlank()) nombre else telefonoOCorreo
                            onLoginExitoso(userDisplay)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (esRegistro) "Registrarme y Entrar" else "Entrar", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = {
                        esRegistro = !esRegistro
                        errorMensaje = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (esRegistro) "¿Ya tienes cuenta? Inicia sesión aquí"
                        else "¿No tienes cuenta? Regístrate gratis"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    nombreUsuario: String,
    publicaciones: List<PublicacionEmpleo>,
    onAgregarPublicacion: (PublicacionEmpleo) -> Unit,
    onCerrarSesion: () -> Unit
) {
    var pestanaSeleccionada by remember { mutableStateOf(0) }
    var mostrarFiltros by remember { mutableStateOf(false) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var publicacionDetalle by remember { mutableStateOf<PublicacionEmpleo?>(null) }

    var textoBusqueda by remember { mutableStateOf("") }
    var filtroMunicipio by remember { mutableStateOf("Todos los municipios") }
    var filtroCategoria by remember { mutableStateOf("Todas") }
    var filtroModalidad by remember { mutableStateOf(ModalidadTrabajo.TODOS) }

    val tipoActual = if (pestanaSeleccionada == 0) TipoPublicacion.OFREZCO_EMPLEO else TipoPublicacion.BUSCO_TRABAJO

    val publicacionesFiltradas = publicaciones.filter { pub ->
        pub.tipo == tipoActual &&
                (filtroMunicipio == "Todos los municipios" || pub.municipio == filtroMunicipio) &&
                (filtroCategoria == "Todas" || pub.categoria == filtroCategoria) &&
                (filtroModalidad == ModalidadTrabajo.TODOS || pub.modalidad == filtroModalidad) &&
                (textoBusqueda.isBlank() ||
                        pub.tituloPuesto.contains(textoBusqueda, ignoreCase = true) ||
                        pub.descripcionDetallada.contains(textoBusqueda, ignoreCase = true) ||
                        pub.direccionExacta.contains(textoBusqueda, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Tu Empleo • Villa Clara", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Hola, $nombreUsuario", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D47A1),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { mostrarFiltros = !mostrarFiltros }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filtros")
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { mostrarFormulario = true },
                containerColor = Color(0xFF00897B),
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = "Publicar") },
                text = { Text("Publicar Anuncio") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F9))
        ) {
            TabRow(selectedTabIndex = pestanaSeleccionada) {
                Tab(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    text = { Text("Ofertas de Empleo", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    text = { Text("Buscan Trabajo", fontWeight = FontWeight.SemiBold) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    placeholder = { Text("Buscar oficio, reparto, palabra...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { mostrarFiltros = !mostrarFiltros },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "Filtrar")
                }
            }

            if (mostrarFiltros) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Filtrar Preferencias (Villa Clara)", fontWeight = FontWeight.Bold)
                            TextButton(onClick = {
                                filtroMunicipio = "Todos los municipios"
                                filtroCategoria = "Todas"
                                filtroModalidad = ModalidadTrabajo.TODOS
                                textoBusqueda = ""
                            }) {
                                Text("Limpiar")
                            }
                        }

                        SelectorDesplegable(
                            etiqueta = "Municipio",
                            opciones = MUNICIPIOS_VILLA_CLARA,
                            seleccionado = filtroMunicipio,
                            onSeleccionar = { filtroMunicipio = it }
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        SelectorDesplegable(
                            etiqueta = "Categoría / Sector",
                            opciones = CATEGORIAS_EMPLEO,
                            seleccionado = filtroCategoria,
                            onSeleccionar = { filtroCategoria = it }
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Modalidad de Pago:", fontSize = 12.sp, color = Color.Gray)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ModalidadTrabajo.values()) { mod ->
                                FilterChip(
                                    selected = filtroModalidad == mod,
                                    onClick = { filtroModalidad = mod },
                                    label = { Text(mod.etiqueta, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }
            }

            if (publicacionesFiltradas.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "No hay publicaciones con esos filtros en Villa Clara.\n¡Sé el primero en publicar!",
                        color = Color.Gray,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(publicacionesFiltradas) { pub ->
                        TarjetaPublicacion(pub = pub, onClick = { publicacionDetalle = pub })
                    }
                    item { Spacer(modifier = Modifier.height(70.dp)) }
                }
            }
        }
    }

    if (mostrarFormulario) {
        DialogoCrearPublicacion(
            nombreUsuarioDefecto = nombreUsuario,
            tipoInicial = tipoActual,
            onDismiss = { mostrarFormulario = false },
            onGuardar = { nueva ->
                onAgregarPublicacion(nueva)
                mostrarFormulario = false
            }
        )
    }

    publicacionDetalle?.let { pub ->
        AlertDialog(
            onDismissRequest = { publicacionDetalle = null },
            title = { Text(pub.tituloPuesto, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    EtiquetaDetalle("Tipo", pub.tipo.titulo)
                    EtiquetaDetalle("Municipio", "${pub.municipio}, Villa Clara")
                    EtiquetaDetalle("Lugar Exacto", pub.direccionExacta)
                    EtiquetaDetalle("Categoría", pub.categoria)
                    EtiquetaDetalle("Modalidad", "${pub.modalidad.etiqueta} • ${pub.jornada.etiqueta}")
                    EtiquetaDetalle("Salario / Tarifa", "${pub.salarioOPrecio} (${pub.moneda})")
                    EtiquetaDetalle("Experiencia / Requisitos", pub.experienciaRequerida)
                    EtiquetaDetalle("Condiciones / Herramientas", pub.beneficiosOHerramientas)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Descripción:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(pub.descripcionDetallada, fontSize = 14.sp)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text("Contacto:", fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
                    Text("Nombre: ${pub.nombreContacto}")
                    Text("Teléfono / WhatsApp: ${pub.telefonoWhatsApp}", fontWeight = FontWeight.Bold)
                    Text("Horario de contacto: ${pub.horarioContacto}", fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(onClick = { publicacionDetalle = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun TarjetaPublicacion(pub: PublicacionEmpleo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = pub.modalidad.etiqueta,
                        color = Color(0xFF0D47A1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${pub.salarioOPrecio} ${pub.moneda}",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00897B),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(pub.tituloPuesto, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${pub.municipio} • ${pub.direccionExacta}", fontSize = 13.sp, color = Color.DarkGray)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(pub.descripcionDetallada, fontSize = 13.sp, color = Color.Gray, maxLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Toca para ver detalles y teléfono →", fontSize = 12.sp, color = Color(0xFF0D47A1), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun DialogoCrearPublicacion(
    nombreUsuarioDefecto: String,
    tipoInicial: TipoPublicacion,
    onDismiss: () -> Unit,
    onGuardar: (PublicacionEmpleo) -> Unit
) {
    var tipoSeleccionado by remember { mutableStateOf(tipoInicial) }
    var titulo by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Gastronomía y Cocina") }
    var modalidad by remember { mutableStateOf(ModalidadTrabajo.FIJO) }
    var jornada by remember { mutableStateOf(JornadaLaboral.COMPLETA) }
    var municipio by remember { mutableStateOf("Santa Clara") }
    var direccionExacta by remember { mutableStateOf("") }
    var salario by remember { mutableStateOf("") }
    var moneda by remember { mutableStateOf("CUP") }
    var experiencia by remember { mutableStateOf("") }
    var beneficios by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var contacto by remember { mutableStateOf(nombreUsuarioDefecto) }
    var telefono by remember { mutableStateOf("+53 ") }
    var horario by remember { mutableStateOf("8:00 AM - 6:00 PM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publicar en Villa Clara", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TipoPublicacion.values().forEach { tipo ->
                        FilterChip(
                            selected = tipoSeleccionado == tipo,
                            onClick = { tipoSeleccionado = tipo },
                            label = { Text(tipo.titulo, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text(if (tipoSeleccionado == TipoPublicacion.OFREZCO_EMPLEO) "Puesto que necesitas *" else "Oficio o puesto que buscas *") },
                    modifier = Modifier.fillMaxWidth()
                )

                SelectorDesplegable(
                    etiqueta = "Categoría",
                    opciones = CATEGORIAS_EMPLEO.drop(1),
                    seleccionado = categoria,
                    onSeleccionar = { categoria = it }
                )

                SelectorDesplegable(
                    etiqueta = "Municipio (Villa Clara)",
                    opciones = MUNICIPIOS_VILLA_CLARA.drop(1),
                    seleccionado = municipio,
                    onSeleccionar = { municipio = it }
                )

                OutlinedTextField(
                    value = direccionExacta,
                    onValueChange = { direccionExacta = it },
                    label = { Text("Lugar exacto (Reparto, calle, referencia) *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = salario,
                        onValueChange = { salario = it },
                        label = { Text("Salario / Precio *") },
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = moneda,
                        onValueChange = { moneda = it },
                        label = { Text("Moneda") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Modalidad:", fontSize = 12.sp, color = Color.Gray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ModalidadTrabajo.values().drop(1)) { mod ->
                        FilterChip(
                            selected = modalidad == mod,
                            onClick = { modalidad = mod },
                            label = { Text(mod.etiqueta, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Jornada:", fontSize = 12.sp, color = Color.Gray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(JornadaLaboral.values()) { jor ->
                        FilterChip(
                            selected = jornada == jor,
                            onClick = { jornada = jor },
                            label = { Text(jor.etiqueta, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = experiencia,
                    onValueChange = { experiencia = it },
                    label = { Text("Experiencia / Habilidades") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = beneficios,
                    onValueChange = { beneficios = it },
                    label = { Text("Extras (Ej: Almuerzo, transporte, herramientas propias)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción detallada del trabajo") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                OutlinedTextField(
                    value = contacto,
                    onValueChange = { contacto = it },
                    label = { Text("Nombre de contacto") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono / WhatsApp *") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = horario,
                    onValueChange = { horario = it },
                    label = { Text("Horario para llamar") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titulo.isNotBlank() && direccionExacta.isNotBlank() && telefono.length > 4) {
                        onGuardar(
                            PublicacionEmpleo(
                                id = (100..99999).random(),
                                tipo = tipoSeleccionado,
                                tituloPuesto = titulo,
                                categoria = categoria,
                                modalidad = modalidad,
                                jornada = jornada,
                                municipio = municipio,
                                direccionExacta = direccionExacta,
                                salarioOPrecio = salario.ifBlank { "A convenir" },
                                moneda = moneda.ifBlank { "CUP" },
                                experienciaRequerida = experiencia.ifBlank { "No especificada" },
                                beneficiosOHerramientas = beneficios.ifBlank { "Ninguno especificado" },
                                descripcionDetallada = descripcion.ifBlank { "Contactar para más detalles." },
                                nombreContacto = contacto,
                                telefonoWhatsApp = telefono,
                                horarioContacto = horario
                            )
                        )
                    }
                }
            ) {
                Text("Publicar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorDesplegable(
    etiqueta: String,
    opciones: List<String>,
    seleccionado: String,
    onSeleccionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = !expandido }
    ) {
        OutlinedTextField(
            value = seleccionado,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onSeleccionar(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun EtiquetaDetalle(titulo: String, valor: String) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(titulo, fontSize = 11.sp, color = Color.Gray)
        Text(valor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
