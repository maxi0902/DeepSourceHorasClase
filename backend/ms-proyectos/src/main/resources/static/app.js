//Este es el bloque de las direcciones de los dos microservicios
const API = "/api/v1";
const API_USUARIOS = "http://localhost:8081/api/v1";

//Este es el bloque de los textos de los estados
const ESTADOS_PROYECTO = { EN_CURSO: "En curso", RETRASADO: "Retrasado", COMPLETADO: "Completado" };
const ESTADOS_TAREA = { BACKLOG: "Backlog", TODO: "Abierta", DOING: "En curso", DONE: "Completada" };
const TIPOS_HORA = { REGULAR: "Regular", EXTRA: "Extra", NO_FACTURABLE: "No facturable" };

//Este es el bloque de los datos que se muestran en la página
let usuarios = [];
let proyectos = [];
let tareas = [];
let integrantes = {};
let registros = [];

//Este es el bloque que evita que un texto se lea como HTML
function texto(valor) {
    return String(valor ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}

//Este es el bloque que convierte minutos al formato "2h 30m"
function formatearHoras(minutos) {
    const horas = Math.floor(minutos / 60);
    const resto = minutos % 60;
    return horas + "h " + (resto < 10 ? "0" + resto : resto) + "m";
}

//Este es el bloque que muestra un aviso arriba de la página
function mostrarAviso(mensaje, esError = true) {
    const aviso = document.getElementById("aviso");
    aviso.textContent = mensaje;
    aviso.className = esError ? "aviso" : "aviso ok";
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

//Este es el bloque que busca el nombre de una persona
function nombreUsuario(id) {
    const usuario = usuarios.find(u => u.id === id);
    return usuario ? usuario.nombre : "Usuario " + id;
}

//Este es el bloque que pide todo a los microservicios y dibuja la página
async function cargarTodo() {
    document.getElementById("aviso").className = "aviso oculto";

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

    dibujarSelectores();
    dibujarProyectos();
    dibujarHoras();
}

//Este es el bloque que llena los selectores de líder y de proyecto
function dibujarSelectores() {
    const lideres = usuarios.filter(u => u.perfil === "LEADER");
    document.getElementById("proyectoLider").innerHTML = lideres.length
        ? lideres.map(u => `<option value="${u.id}">${texto(u.nombre)}</option>`).join("")
        : `<option value="2">Ana Pérez</option>`;

    document.getElementById("tareaProyecto").innerHTML =
        proyectos.map(p => `<option value="${p.id}">${texto(p.nombre)}</option>`).join("");
}

//Este es el bloque que dibuja cada proyecto con sus integrantes y tareas
function dibujarProyectos() {
    const lista = document.getElementById("listaProyectos");
    if (proyectos.length === 0) {
        lista.innerHTML = `<p class="ayuda">Todavía no hay proyectos.</p>`;
        return;
    }
    lista.innerHTML = proyectos.map(p => {
        const suyos = integrantes[p.id] ?? [];
        const tareasDelProyecto = tareas.filter(t => t.proyectoId === p.id);

        const casillas = usuarios.map(u => `
            <label><input type="checkbox" ${suyos.includes(u.id) ? "checked" : ""}
                onchange="cambiarIntegrante(${p.id}, ${u.id}, this.checked)"> ${texto(u.nombre)}</label>`).join("");

        const filasTareas = tareasDelProyecto.map(t => `
            <div class="fila">
                <strong>${texto(t.nombre)}</strong>
                ${t.urgente ? `<span class="urgente">⚠ Urgente</span>` : ""}
                <span>· ${t.usuarioId ? texto(nombreUsuario(t.usuarioId)) : "Disponible"}</span>
                <select onchange="cambiarEstadoTarea(${t.id}, this.value)">
                    ${Object.entries(ESTADOS_TAREA).map(([codigo, nombre]) =>
                        `<option value="${codigo}" ${t.estado === codigo ? "selected" : ""}>${nombre}</option>`).join("")}
                </select>
                <button class="boton-chico boton-peligro" onclick="borrarTarea(${t.id})">Borrar tarea</button>
            </div>`).join("");

        return `
        <div class="tarjeta proyecto" style="border-left-color: ${texto(p.color || "#5B48C2")}">
            <div class="proyecto-cabecera">
                <div>
                    <h3>${texto(p.nombre)}</h3>
                    <p class="ayuda">${texto(p.cliente)} · Líder: ${texto(nombreUsuario(p.liderId))} · Entrega: ${texto(p.fechaFin || "sin fecha")}
                        ${p.urgente ? ` · <span class="urgente">⚠ Ticket urgente</span>` : ""}</p>
                </div>
                <button class="boton-chico boton-peligro" onclick="borrarProyecto(${p.id})">Borrar proyecto</button>
            </div>
            <div class="fila">
                Estado
                <select id="estado-${p.id}">
                    ${Object.entries(ESTADOS_PROYECTO).map(([codigo, nombre]) =>
                        `<option value="${codigo}" ${p.estado === codigo ? "selected" : ""}>${nombre}</option>`).join("")}
                </select>
                Avance <input id="avance-${p.id}" type="number" min="0" max="100" value="${p.avance}" style="width: 70px"> %
                <button class="boton-chico" onclick="guardarEstadoProyecto(${p.id})">Guardar</button>
            </div>
            <div class="integrantes"><strong>Integrantes:</strong> ${casillas || `<span class="ayuda">Sin conexión con ms-usuarios</span>`}</div>
            <h3 style="margin-top: 12px">Tareas</h3>
            ${filasTareas || `<p class="ayuda">Este proyecto no tiene tareas.</p>`}
        </div>`;
    }).join("");
}

//Este es el bloque que dibuja las últimas horas y el total por proyecto
function dibujarHoras() {
    const ultimas = [...registros].sort((a, b) => b.id - a.id).slice(0, 20);
    document.getElementById("ultimasHoras").innerHTML = ultimas.map(r => {
        const proyecto = proyectos.find(p => p.id === r.proyectoId);
        const tarea = tareas.find(t => t.id === r.tareaId);
        return `<tr>
            <td>${texto(nombreUsuario(r.usuarioId))}</td>
            <td>${texto(proyecto ? proyecto.nombre : "Proyecto")}</td>
            <td>${texto(tarea ? tarea.nombre : "Tarea")}</td>
            <td>${texto(r.fecha)}</td>
            <td>${texto(TIPOS_HORA[r.tipoHora] ?? r.tipoHora)}</td>
            <td>${formatearHoras(r.minutos)}</td>
        </tr>`;
    }).join("");

    document.getElementById("totalesProyecto").innerHTML = proyectos.map(p => {
        const total = registros.filter(r => r.proyectoId === p.id).reduce((suma, r) => suma + r.minutos, 0);
        return `<tr><td>${texto(p.nombre)}</td><td>${formatearHoras(total)}</td></tr>`;
    }).join("");
}

//Este es el bloque que crea un proyecto con los datos del formulario
async function crearProyecto(evento) {
    evento.preventDefault();
    const proyecto = {
        nombre: document.getElementById("proyectoNombre").value,
        cliente: document.getElementById("proyectoCliente").value,
        liderId: Number(document.getElementById("proyectoLider").value),
        fechaFin: document.getElementById("proyectoFecha").value,
        estado: document.getElementById("proyectoEstado").value,
        avance: Number(document.getElementById("proyectoAvance").value),
        color: document.getElementById("proyectoColor").value.toUpperCase(),
        urgente: document.getElementById("proyectoUrgente").checked
    };
    try {
        await pedir(API + "/proyectos", { method: "POST", body: JSON.stringify(proyecto) });
        evento.target.reset();
        await cargarTodo();
        mostrarAviso("Proyecto creado: " + proyecto.nombre, false);
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque que guarda el estado y el avance de un proyecto
async function guardarEstadoProyecto(id) {
    const proyecto = proyectos.find(p => p.id === id);
    const cambios = {
        ...proyecto,
        estado: document.getElementById("estado-" + id).value,
        avance: Number(document.getElementById("avance-" + id).value)
    };
    try {
        await pedir(API + "/proyectos/" + id, { method: "PUT", body: JSON.stringify(cambios) });
        await cargarTodo();
        mostrarAviso("Proyecto actualizado: " + proyecto.nombre, false);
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
        await cargarTodo();
        mostrarAviso("Proyecto borrado", false);
    } catch (e) {
        mostrarAviso("No se puede borrar: " + e.message);
    }
}

//Este es el bloque que agrega o quita una persona de un proyecto
async function cambiarIntegrante(proyectoId, usuarioId, marcado) {
    try {
        await pedir(API + "/proyectos/" + proyectoId + "/integrantes/" + usuarioId, { method: marcado ? "POST" : "DELETE" });
        await cargarTodo();
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque que crea una tarea con los datos del formulario
async function crearTarea(evento) {
    evento.preventDefault();
    const tarea = {
        proyectoId: Number(document.getElementById("tareaProyecto").value),
        nombre: document.getElementById("tareaNombre").value,
        estado: document.getElementById("tareaEstado").value,
        urgente: document.getElementById("tareaUrgente").checked
    };
    try {
        await pedir(API + "/tareas", { method: "POST", body: JSON.stringify(tarea) });
        evento.target.reset();
        await cargarTodo();
        mostrarAviso("Tarea creada: " + tarea.nombre, false);
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque que cambia el estado de una tarea
async function cambiarEstadoTarea(id, estado) {
    try {
        await pedir(API + "/tareas/" + id, { method: "PUT", body: JSON.stringify({ estado: estado }) });
        await cargarTodo();
    } catch (e) {
        mostrarAviso(e.message);
    }
}

//Este es el bloque que borra una tarea (si tiene horas, el servidor responde 409)
async function borrarTarea(id) {
    if (!confirm("¿Borrar esta tarea?")) {
        return;
    }
    try {
        await pedir(API + "/tareas/" + id, { method: "DELETE" });
        await cargarTodo();
        mostrarAviso("Tarea borrada", false);
    } catch (e) {
        mostrarAviso("No se puede borrar: " + e.message);
    }
}

//Este es el bloque que carga todo al abrir la página
cargarTodo();
