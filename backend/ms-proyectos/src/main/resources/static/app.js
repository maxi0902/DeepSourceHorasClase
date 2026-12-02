//Este es el bloque de las direcciones de los dos microservicios
const API = "/api/v1";
const API_USUARIOS = "http://localhost:8081/api/v1";

//Este es el bloque de los textos de los estados y las columnas del tablero
const ESTADOS_PROYECTO = { EN_CURSO: "En curso", RETRASADO: "Retrasado", COMPLETADO: "Completado" };
const ESTADOS_TAREA = { BACKLOG: "Backlog", TODO: "Abierta", DOING: "En curso", DONE: "Completada" };
const COLUMNAS = [
    { estado: "BACKLOG", titulo: "Backlog" },
    { estado: "TODO", titulo: "To Do" },
    { estado: "DOING", titulo: "Doing" },
    { estado: "DONE", titulo: "Done" }
];
const TIPOS_HORA = { REGULAR: "Regular", EXTRA: "Extra", NO_FACTURABLE: "No facturable" };
const COLORES_AVATAR = ["#E0457B", "#7C5CFF", "#2BB3A3", "#E8963A", "#4A90E2", "#B455D9", "#4FAE5C"];

//Este es el bloque de los íconos que se repiten
const ICONO_CARPETA = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 6.5A1.5 1.5 0 0 1 4.5 5h4l2 2h9A1.5 1.5 0 0 1 21 8.5v9a1.5 1.5 0 0 1-1.5 1.5h-15A1.5 1.5 0 0 1 3 17.5z"/></svg>`;
const ICONO_RELOJ = `<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/></svg>`;
const ICONO_BANDERA = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 21V4h11l-2 4 2 4H6"/></svg>`;
const ICONO_CERRAR = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>`;

//Este es el bloque de los datos que se muestran en la página
let usuarios = [];
let proyectos = [];
let tareas = [];
let integrantes = {};
let registros = [];

//Este es el bloque de lo que está abierto en la pantalla
let vistaActual = "proyectos";
let proyectoAbierto = null;
let tareaAbierta = null;
let ventanaAbierta = null;
let columnaCreando = null;
let tareaArrastrada = null;

//Este es el bloque que evita que un texto se lea como HTML
function texto(valor) {
    return String(valor ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}

//Este es el bloque que convierte minutos al formato de DeepSource: "30 min", "1 h", "1 h 30 min"
function tiempo(minutos) {
    const horas = Math.floor(minutos / 60);
    const resto = minutos % 60;
    if (horas === 0) {
        return resto + " min";
    }
    return resto === 0 ? horas + " h" : horas + " h " + resto + " min";
}

//Este es el bloque que muestra una fecha 2026-12-31 como 31-12-2026
function fecha(valor) {
    if (!valor) {
        return "—";
    }
    const [anio, mes, dia] = valor.split("-");
    return dia + "-" + mes + "-" + anio;
}

//Este es el bloque de los nombres y avatares de las personas
function usuario(id) {
    return usuarios.find(u => u.id === id);
}

function nombreUsuario(id) {
    const u = usuario(id);
    return u ? u.nombre : "Usuario " + id;
}

function nombreCorto(id) {
    const partes = nombreUsuario(id).split(" ");
    return partes.length > 1 ? partes[0] + " " + partes[1][0] + "." : partes[0];
}

function avatar(id, clase = "") {
    const iniciales = nombreUsuario(id).split(" ").map(p => p[0]).slice(0, 2).join("").toUpperCase();
    const color = COLORES_AVATAR[(id - 1) % COLORES_AVATAR.length];
    return `<span class="avatar ${clase}" style="background:${color}" title="${texto(nombreUsuario(id))}">${texto(iniciales)}</span>`;
}

function avatares(ids) {
    const visibles = ids.slice(0, 4).map(id => avatar(id)).join("");
    const resto = ids.length > 4 ? `<span class="avatar mas">+${ids.length - 4}</span>` : "";
    return `<div class="avatares">${visibles}${resto}</div>`;
}

//Este es el bloque de los minutos registrados en una tarea o en un proyecto
function minutosDeTarea(tareaId) {
    return registros.filter(r => r.tareaId === tareaId).reduce((suma, r) => suma + r.minutos, 0);
}

function minutosDeProyecto(proyectoId) {
    return registros.filter(r => r.proyectoId === proyectoId).reduce((suma, r) => suma + r.minutos, 0);
}

//Este es el bloque que muestra un aviso abajo a la derecha por unos segundos
let temporizadorAviso = null;
function mostrarAviso(mensaje, esError = true) {
    const aviso = document.getElementById("aviso");
    aviso.textContent = mensaje;
    aviso.className = esError ? "aviso" : "aviso ok";
    aviso.hidden = false;
    clearTimeout(temporizadorAviso);
    temporizadorAviso = setTimeout(() => aviso.hidden = true, 4500);
}

//Este es el bloque que hace una petición y entrega el error del servidor si falla
async function pedir(url, opciones = {}) {
    const respuesta = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...opciones
    });
    if (!respuesta.ok) {
        let mensaje = "Error " + respuesta.status;
        try {
            const cuerpo = await respuesta.json();
            mensaje = cuerpo.mensaje ?? Object.values(cuerpo).join(" · ");
        } catch (e) {
            //Este es el bloque para respuestas de error sin cuerpo
        }
        throw new Error(mensaje);
    }
    if (respuesta.status === 204 || respuesta.headers.get("content-length") === "0") {
        return null;
    }
    const contenido = await respuesta.text();
    return contenido ? JSON.parse(contenido) : null;
}

//Este es el bloque que pide todo a los microservicios y vuelve a dibujar la página
async function cargarTodo() {
    //Este es el bloque de las personas, que vienen de ms-usuarios
    try {
        usuarios = await pedir(API_USUARIOS + "/usuarios");
    } catch (e) {
        usuarios = [];
        mostrarAviso("No se pudo conectar con ms-usuarios (puerto 8081). Igual puedes trabajar con proyectos y tareas.");
    }

    //Este es el bloque de proyectos, tareas, integrantes y horas, que vienen de ms-proyectos
    try {
        proyectos = await pedir(API + "/proyectos");
        tareas = await pedir(API + "/tareas");
        registros = await pedir(API + "/registros");
        integrantes = {};
        for (const proyecto of proyectos) {
            integrantes[proyecto.id] = await pedir(API + "/proyectos/" + proyecto.id + "/integrantes");
        }
    } catch (e) {
        mostrarAviso("No se pudo conectar con ms-proyectos (puerto 8082).");
        return;
    }

    const ahora = new Date();
    document.getElementById("ultimaCarga").textContent =
        "Actualizado a las " + ahora.toLocaleTimeString("es-CL", { hour: "2-digit", minute: "2-digit" });
    dibujar();
}

//Este es el bloque que dibuja la vista que está abierta y la ventana, si hay una
function dibujar() {
    if (vistaActual === "proyectos") {
        dibujarProyectos();
    } else if (vistaActual === "tablero") {
        dibujarTablero();
    } else {
        dibujarHoras();
    }
    if (ventanaAbierta === "tarea") {
        dibujarVentanaTarea();
    } else if (ventanaAbierta === "integrantes") {
        dibujarVentanaIntegrantes();
    }
}

//Este es el bloque que cambia entre Mis Proyectos, el tablero y Horas registradas
function irA(vista) {
    vistaActual = vista;
    document.getElementById("vistaProyectos").hidden = vista !== "proyectos";
    document.getElementById("vistaTablero").hidden = vista !== "tablero";
    document.getElementById("vistaHoras").hidden = vista !== "horas";
    document.querySelectorAll(".menu-item").forEach(boton => {
        const menu = vista === "tablero" ? "proyectos" : vista;
        boton.classList.toggle("activo", boton.dataset.menu === menu);
    });
    dibujar();
}

//Este es el bloque que llena un selector y deja marcada la opción que ya estaba elegida
function llenarSelector(id, opciones) {
    const selector = document.getElementById(id);
    const elegida = selector.value;
    selector.innerHTML = opciones.map(([valor, nombre]) => `<option value="${valor}">${texto(nombre)}</option>`).join("");
    if (opciones.some(([valor]) => String(valor) === elegida)) {
        selector.value = elegida;
    }
}

//Este es el bloque que dibuja la tabla de Mis Proyectos con sus filtros
function dibujarProyectos() {
    const lideres = usuarios.filter(u => u.perfil === "LEADER");
    llenarSelector("filtroLider", [["", "Líder"], ...lideres.map(u => [u.id, u.nombre])]);

    const busqueda = document.getElementById("buscarProyecto").value.trim().toLowerCase();
    const estado = document.getElementById("filtroEstado").value;
    const lider = document.getElementById("filtroLider").value;

    const lista = proyectos.filter(p =>
        (p.nombre + " " + p.cliente).toLowerCase().includes(busqueda) &&
        (estado === "" || p.estado === estado) &&
        (lider === "" || p.liderId === Number(lider)));

    document.getElementById("contadorProyectos").textContent = proyectos.length;
    document.getElementById("listaProyectos").innerHTML = lista.length === 0
        ? `<p class="vacio">No hay proyectos con esos filtros.</p>`
        : lista.map(p => `
            <div class="fila-proyecto" role="button" tabindex="0" onclick="abrirProyecto(${p.id})"
                 onkeydown="if (event.key === 'Enter') abrirProyecto(${p.id})">
                <span class="nombre-proyecto">${ICONO_CARPETA}${texto(p.nombre)} ${p.urgente ? `<span class="urgente">Urgente</span>` : ""}</span>
                <span>${texto(p.cliente.toUpperCase())}</span>
                <span class="persona">${avatar(p.liderId)}${texto(nombreUsuario(p.liderId))}</span>
                <span class="progreso"><span class="barra-progreso"><i style="width:${p.avance}%"></i></span>${p.avance}%</span>
                <span><span class="pill ${p.estado}">${ESTADOS_PROYECTO[p.estado] ?? p.estado}</span></span>
                <span>${fecha(p.fechaFin)}</span>
                <span>${tareas.filter(t => t.proyectoId === p.id).length}</span>
                ${avatares(integrantes[p.id] ?? [])}
            </div>`).join("");
}

//Este es el bloque que abre el tablero de un proyecto
function abrirProyecto(id) {
    proyectoAbierto = id;
    columnaCreando = null;
    document.getElementById("buscarTarea").value = "";
    document.getElementById("filtroPersona").value = "";
    document.getElementById("filtroPrioridad").value = "";
    irA("tablero");
}

//Este es el bloque que dibuja el tablero con las columnas Backlog, To Do, Doing y Done
function dibujarTablero() {
    const p = proyectos.find(proyecto => proyecto.id === proyectoAbierto);
    if (!p) {
        irA("proyectos");
        return;
    }
    const suyos = integrantes[p.id] ?? [];
    document.getElementById("tableroNombre").textContent = p.nombre;
    document.getElementById("tableroInfo").innerHTML = `
        <span>Cliente <b>${texto(p.cliente)}</b></span>
        <span class="persona">Líder ${avatar(p.liderId)}<b>${texto(nombreUsuario(p.liderId))}</b></span>
        <span>Entrega <b>${fecha(p.fechaFin)}</b></span>
        <span class="progreso">Avance <span class="barra-progreso"><i style="width:${p.avance}%"></i></span><b>${p.avance}%</b></span>
        <span class="pill ${p.estado}">${ESTADOS_PROYECTO[p.estado] ?? p.estado}</span>
        <span>Horas del proyecto <b>${tiempo(minutosDeProyecto(p.id))}</b></span>
        ${p.urgente ? `<span class="urgente">Ticket urgente abierto</span>` : ""}
        ${suyos.length ? avatares(suyos) : `<span>Sin integrantes</span>`}`;

    llenarSelector("filtroPersona", [["", "Todos"], ["libre", "Disponibles"], ...suyos.map(id => [id, nombreUsuario(id)])]);

    const busqueda = document.getElementById("buscarTarea").value.trim().toLowerCase();
    const persona = document.getElementById("filtroPersona").value;
    const prioridad = document.getElementById("filtroPrioridad").value;
    const visibles = tareas.filter(t =>
        t.proyectoId === p.id &&
        t.nombre.toLowerCase().includes(busqueda) &&
        (persona === "" || (persona === "libre" ? !t.usuarioId : t.usuarioId === Number(persona))) &&
        (prioridad === "" || t.urgente));

    document.getElementById("tablero").innerHTML = COLUMNAS.map(columna => {
        const deLaColumna = visibles.filter(t => t.estado === columna.estado);
        const crear = columnaCreando === columna.estado
            ? `<form class="nueva-tarjeta" onsubmit="crearTarea(event, '${columna.estado}')">
                   <input type="text" id="nombreNuevaTarea" placeholder="Nombre de la tarea" required maxlength="120">
                   <label class="casilla"><input type="checkbox" id="urgenteNuevaTarea"> Urgente</label>
                   <div class="fila-botones">
                       <button class="boton" type="submit">Crear</button>
                       <button class="cancelar" type="button" onclick="mostrarCrearTarea(null)">Cancelar</button>
                   </div>
               </form>`
            : `<button class="crear-tarea" onclick="mostrarCrearTarea('${columna.estado}')">+ Crear tarea</button>`;
        return `
            <div>
                <div class="columna-titulo ${columna.estado}">${columna.titulo} (${deLaColumna.length})</div>
                <div class="columna" ondragover="permitirSoltar(event)" ondragleave="this.classList.remove('encima')"
                     ondrop="soltarTarea(event, '${columna.estado}')">
                    ${deLaColumna.map(tarjetaTarea).join("")}
                    ${crear}
                </div>
            </div>`;
    }).join("");

    const campoNuevo = document.getElementById("nombreNuevaTarea");
    if (campoNuevo) {
        campoNuevo.focus();
    }
}

//Este es el bloque de la tarjeta de una tarea dentro de una columna
function tarjetaTarea(t) {
    const dueno = t.usuarioId ? avatar(t.usuarioId) : `<span class="disponible">Disponible</span>`;
    return `
        <button class="tarjeta" draggable="true" ondragstart="iniciarArrastre(event, ${t.id})" onclick="abrirTarea(${t.id})">
            <span class="tarjeta-nombre">${texto(t.nombre)}</span>
            ${t.urgente ? `<span class="urgente" style="align-self:flex-start">Urgente</span>` : ""}
            <span class="tarjeta-pie"><span class="minutos">${tiempo(minutosDeTarea(t.id))}</span>${dueno}</span>
        </button>`;
}

//Este es el bloque que mueve una tarea a otra columna al arrastrarla
function iniciarArrastre(evento, id) {
    tareaArrastrada = id;
    evento.dataTransfer.setData("text/plain", String(id));
    evento.dataTransfer.effectAllowed = "move";
}

function permitirSoltar(evento) {
    evento.preventDefault();
    evento.currentTarget.classList.add("encima");
}

function soltarTarea(evento, estado) {
    evento.preventDefault();
    evento.currentTarget.classList.remove("encima");
    const tarea = tareas.find(t => t.id === tareaArrastrada);
    tareaArrastrada = null;
    if (tarea && tarea.estado !== estado) {
        moverTarea(tarea.id, estado);
    }
}

async function moverTarea(id, estado) {
    try {
        await pedir(API + "/tareas/" + id, { method: "PUT", body: JSON.stringify({ estado: estado }) });
        await cargarTodo();
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque que muestra u oculta el formulario para crear una tarea en una columna
function mostrarCrearTarea(estado) {
    columnaCreando = estado;
    dibujarTablero();
}

async function crearTarea(evento, estado) {
    evento.preventDefault();
    const tarea = {
        proyectoId: proyectoAbierto,
        nombre: document.getElementById("nombreNuevaTarea").value.trim(),
        estado: estado,
        urgente: document.getElementById("urgenteNuevaTarea").checked
    };
    try {
        await pedir(API + "/tareas", { method: "POST", body: JSON.stringify(tarea) });
        columnaCreando = null;
        await cargarTodo();
        mostrarAviso("Tarea creada: " + tarea.nombre, false);
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque que abre y cierra la ventana
function abrirVentana(tipo, chica = false) {
    ventanaAbierta = tipo;
    document.getElementById("modal").className = chica ? "modal chico" : "modal";
    document.getElementById("fondoModal").hidden = false;
}

function cerrarVentana() {
    ventanaAbierta = null;
    tareaAbierta = null;
    document.getElementById("fondoModal").hidden = true;
}

function cerrarSiEsFondo(evento) {
    if (evento.target.id === "fondoModal") {
        cerrarVentana();
    }
}

document.addEventListener("keydown", evento => {
    if (evento.key === "Escape" && ventanaAbierta) {
        cerrarVentana();
    }
});

//Este es el bloque que abre una tarea con su tiempo registrado y sus actividades
function abrirTarea(id) {
    tareaAbierta = id;
    abrirVentana("tarea");
    dibujarVentanaTarea();
}

function dibujarVentanaTarea() {
    const t = tareas.find(tarea => tarea.id === tareaAbierta);
    if (!t) {
        cerrarVentana();
        return;
    }
    const p = proyectos.find(proyecto => proyecto.id === t.proyectoId);
    const horas = registros
        .filter(r => r.tareaId === t.id)
        .sort((a, b) => b.fecha.localeCompare(a.fecha) || b.id - a.id);

    //Este es el bloque del total de minutos de cada persona en la tarea
    const porPersona = {};
    horas.forEach(r => porPersona[r.usuarioId] = (porPersona[r.usuarioId] ?? 0) + r.minutos);

    const asignado = t.usuarioId
        ? `<p class="valor">${avatar(t.usuarioId)}${texto(nombreUsuario(t.usuarioId))}</p>`
        : `<p class="valor suave">Disponible: se toma desde la app</p>`;

    document.getElementById("modal").innerHTML = `
        <div class="modal-cabecera">
            <h2>${texto(t.nombre)}</h2>
            <div class="acciones">
                <span class="chip-tiempo">${ICONO_RELOJ}Tiempo registrado: ${tiempo(minutosDeTarea(t.id))}</span>
                <button class="cerrar" onclick="cerrarVentana()" aria-label="Cerrar">${ICONO_CERRAR}</button>
            </div>
        </div>
        <div class="tarea-cuerpo">
            <div>
                <div class="campos">
                    <div>
                        <p class="etiqueta">Estado</p>
                        <select class="select-estado ${t.estado}" onchange="moverTarea(${t.id}, this.value)" aria-label="Estado de la tarea">
                            ${Object.entries(ESTADOS_TAREA).map(([codigo, nombre]) =>
                                `<option value="${codigo}" ${t.estado === codigo ? "selected" : ""}>${nombre}</option>`).join("")}
                        </select>
                    </div>
                    <div><p class="etiqueta">Asignado</p>${asignado}</div>
                    <div><p class="etiqueta">Prioridad</p><p class="valor">${ICONO_BANDERA}${t.urgente ? "Urgente" : "Sin prioridad"}</p></div>
                    <div><p class="etiqueta">Proyecto</p><p class="valor">${texto(p ? p.nombre : "")}</p></div>
                    <div><p class="etiqueta">Fecha límite</p><p class="valor">${fecha(p ? p.fechaFin : null)}</p></div>
                </div>
                <p class="etiqueta">Tiempo dedicado</p>
                <div class="por-persona">
                    ${Object.keys(porPersona).length
                        ? Object.entries(porPersona).map(([id, minutos]) =>
                            `<div><span class="persona">${avatar(Number(id))}${texto(nombreUsuario(Number(id)))}</span><b>${tiempo(minutos)}</b></div>`).join("")
                        : `<div><span class="valor suave">Sin horas todavía</span></div>`}
                </div>
                <p class="nota">Las horas se registran desde la app DeepSource Horas y llegan aquí por la API.</p>
                <button class="boton-peligro" onclick="borrarTarea(${t.id})">Borrar tarea</button>
            </div>
            <div>
                <div class="pestanas"><span class="activa">Actividades</span></div>
                ${horas.length
                    ? `<ul class="actividades">${horas.map(r => `
                        <li>
                            ${avatar(r.usuarioId, "grande")}
                            <span class="quien">${texto(nombreCorto(r.usuarioId))} <span>Registró ${tiempo(r.minutos)}</span></span>
                            <span class="cuando">${fecha(r.fecha)}</span>
                            <span class="detalle">${texto(r.descripcion || TIPOS_HORA[r.tipoHora] || r.tipoHora)}</span>
                        </li>`).join("")}</ul>`
                    : `<p class="valor suave">Todavía no hay horas registradas en esta tarea.</p>`}
            </div>
        </div>`;
}

//Este es el bloque que borra una tarea (si tiene horas, el servidor responde 409)
async function borrarTarea(id) {
    if (!confirm("¿Borrar esta tarea?")) {
        return;
    }
    try {
        await pedir(API + "/tareas/" + id, { method: "DELETE" });
        cerrarVentana();
        await cargarTodo();
        mostrarAviso("Tarea borrada", false);
    } catch (e) {
        mostrarAviso("No se puede borrar: " + e.message);
    }
}

//Este es el bloque de la ventana para crear o editar un proyecto
function abrirProyectoNuevo() {
    dibujarVentanaProyecto(null);
}

function abrirProyectoEditar() {
    dibujarVentanaProyecto(proyectos.find(p => p.id === proyectoAbierto));
}

function dibujarVentanaProyecto(p) {
    const lideres = usuarios.filter(u => u.perfil === "LEADER");
    const opcionesLider = lideres.length
        ? lideres.map(u => `<option value="${u.id}" ${p && p.liderId === u.id ? "selected" : ""}>${texto(u.nombre)}</option>`).join("")
        : `<option value="${p ? p.liderId : 2}">Ana Pérez</option>`;
    abrirVentana("proyecto", true);
    document.getElementById("modal").innerHTML = `
        <div class="modal-cabecera">
            <h2>${p ? "Editar proyecto" : "Nuevo proyecto"}</h2>
            <button class="cerrar" onclick="cerrarVentana()" aria-label="Cerrar">${ICONO_CERRAR}</button>
        </div>
        <form class="formulario" onsubmit="guardarProyecto(event, ${p ? p.id : "null"})">
            <label class="campo completo">Nombre del proyecto <input id="proyectoNombre" required value="${texto(p ? p.nombre : "")}"></label>
            <label class="campo">Nombre del cliente <input id="proyectoCliente" required value="${texto(p ? p.cliente : "")}"></label>
            <label class="campo">Líder <select id="proyectoLider">${opcionesLider}</select></label>
            <label class="campo">Fecha límite <input id="proyectoFecha" type="date" value="${texto(p ? p.fechaFin : "")}"></label>
            <label class="campo">Estado
                <select id="proyectoEstado">
                    ${Object.entries(ESTADOS_PROYECTO).map(([codigo, nombre]) =>
                        `<option value="${codigo}" ${p && p.estado === codigo ? "selected" : ""}>${nombre}</option>`).join("")}
                </select>
            </label>
            <label class="campo">Progreso (%) <input id="proyectoAvance" type="number" min="0" max="100" value="${p ? p.avance : 0}"></label>
            <label class="campo">Color en la app <input id="proyectoColor" type="color" value="${texto(p && p.color ? p.color : "#5B48C2")}"></label>
            <label class="casilla campo completo"><input id="proyectoUrgente" type="checkbox" ${p && p.urgente ? "checked" : ""}> Tiene un ticket urgente</label>
            <div class="botones">
                ${p ? `<button class="boton-peligro" type="button" onclick="borrarProyecto(${p.id})">Borrar proyecto</button>` : "<span></span>"}
                <button class="boton" type="submit">${p ? "Guardar cambios" : "Crear proyecto"}</button>
            </div>
        </form>`;
    document.getElementById("proyectoNombre").focus();
}

//Este es el bloque que crea (POST) o actualiza (PUT) un proyecto
async function guardarProyecto(evento, id) {
    evento.preventDefault();
    const proyecto = {
        nombre: document.getElementById("proyectoNombre").value.trim(),
        cliente: document.getElementById("proyectoCliente").value.trim(),
        liderId: Number(document.getElementById("proyectoLider").value),
        fechaFin: document.getElementById("proyectoFecha").value,
        estado: document.getElementById("proyectoEstado").value,
        avance: Number(document.getElementById("proyectoAvance").value),
        color: document.getElementById("proyectoColor").value.toUpperCase(),
        urgente: document.getElementById("proyectoUrgente").checked
    };
    try {
        if (id) {
            await pedir(API + "/proyectos/" + id, { method: "PUT", body: JSON.stringify({ id: id, ...proyecto }) });
        } else {
            const creado = await pedir(API + "/proyectos", { method: "POST", body: JSON.stringify(proyecto) });
            proyectoAbierto = creado.id;
            vistaActual = "tablero";
        }
        cerrarVentana();
        await cargarTodo();
        irA(vistaActual);
        mostrarAviso(id ? "Proyecto actualizado" : "Proyecto creado: " + proyecto.nombre, false);
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque que borra un proyecto (si tiene horas, el servidor responde 409)
async function borrarProyecto(id) {
    if (!confirm("¿Borrar este proyecto con sus tareas?")) {
        return;
    }
    try {
        await pedir(API + "/proyectos/" + id, { method: "DELETE" });
        cerrarVentana();
        proyectoAbierto = null;
        irA("proyectos");
        await cargarTodo();
        mostrarAviso("Proyecto borrado", false);
    } catch (e) {
        mostrarAviso("No se puede borrar: " + e.message);
    }
}

//Este es el bloque de la ventana para agregar o quitar personas del proyecto
function abrirIntegrantes() {
    abrirVentana("integrantes", true);
    dibujarVentanaIntegrantes();
}

function dibujarVentanaIntegrantes() {
    const suyos = integrantes[proyectoAbierto] ?? [];
    document.getElementById("modal").innerHTML = `
        <div class="modal-cabecera">
            <h2>Integrantes del proyecto</h2>
            <button class="cerrar" onclick="cerrarVentana()" aria-label="Cerrar">${ICONO_CERRAR}</button>
        </div>
        <div class="lista-integrantes">
            ${usuarios.length
                ? usuarios.map(u => `
                    <label>
                        <input type="checkbox" ${suyos.includes(u.id) ? "checked" : ""}
                               onchange="cambiarIntegrante(${proyectoAbierto}, ${u.id}, this.checked)">
                        ${avatar(u.id)} ${texto(u.nombre)} <small>${texto(u.cargo ?? "")}</small>
                    </label>`).join("")
                : `<p class="valor suave">Sin conexión con ms-usuarios (puerto 8081).</p>`}
        </div>`;
}

async function cambiarIntegrante(proyectoId, usuarioId, marcado) {
    try {
        await pedir(API + "/proyectos/" + proyectoId + "/integrantes/" + usuarioId, { method: marcado ? "POST" : "DELETE" });
        await cargarTodo();
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque de la vista Horas registradas
function dibujarHoras() {
    llenarSelector("filtroHorasPersona", [["", "Todas las personas"], ...usuarios.map(u => [u.id, u.nombre])]);
    const persona = document.getElementById("filtroHorasPersona").value;
    const filtradas = registros.filter(r => persona === "" || r.usuarioId === Number(persona));

    const ultimas = [...filtradas].sort((a, b) => b.fecha.localeCompare(a.fecha) || b.id - a.id).slice(0, 30);
    document.getElementById("ultimasHoras").innerHTML = ultimas.length
        ? ultimas.map(r => {
            const proyecto = proyectos.find(p => p.id === r.proyectoId);
            const tarea = tareas.find(t => t.id === r.tareaId);
            return `<tr>
                <td><span class="persona">${avatar(r.usuarioId)}${texto(nombreUsuario(r.usuarioId))}</span></td>
                <td>${texto(proyecto ? proyecto.nombre : "Proyecto")}</td>
                <td>${texto(tarea ? tarea.nombre : "Tarea")}</td>
                <td>${fecha(r.fecha)}</td>
                <td>${texto(TIPOS_HORA[r.tipoHora] ?? r.tipoHora)}</td>
                <td><b>${tiempo(r.minutos)}</b></td>
            </tr>`;
        }).join("")
        : `<tr><td colspan="6" class="vacio">No hay horas registradas.</td></tr>`;

    const totales = proyectos
        .map(p => ({ nombre: p.nombre, minutos: filtradas.filter(r => r.proyectoId === p.id).reduce((s, r) => s + r.minutos, 0) }))
        .filter(t => t.minutos > 0)
        .sort((a, b) => b.minutos - a.minutos);
    const mayor = totales.length ? totales[0].minutos : 1;
    document.getElementById("totalesProyecto").innerHTML = totales.length
        ? totales.map(t => `
            <div class="total-proyecto">
                <p><span>${texto(t.nombre)}</span><b>${tiempo(t.minutos)}</b></p>
                <span class="barra-progreso"><i style="width:${Math.round(t.minutos * 100 / mayor)}%"></i></span>
            </div>`).join("")
        : `<p class="valor suave">Sin horas.</p>`;
}

//Este es el bloque que carga todo al abrir la página
cargarTodo();
