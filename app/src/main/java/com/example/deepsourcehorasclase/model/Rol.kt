package com.example.deepsourcehorasclase.model

//Este es el bloque de los roles de la app (POO): una clase abstracta y una subclase por rol.
//Cada subclase cambia (override) lo que puede hacer, y la app solo le pregunta al rol: eso es polimorfismo.
abstract class Rol(val codigo: String, val nombre: String) {

    //Este es el bloque de los permisos; por defecto el rol más básico no puede nada extra
    open val puedeRegistrarHoras: Boolean = true
    open val puedeTomarTareas: Boolean = false
    open val puedeVerEquipo: Boolean = false
    open val puedeAdministrarUsuarios: Boolean = false

    //Este es el bloque que cada rol debe explicar con sus palabras
    abstract fun descripcion(): String

    //Este es el bloque de las pestañas de la barra inferior; las subclases agregan las suyas
    open fun pestanas(): List<String> = listOf("hoy", "proyectos", "semana", "perfil")

    //Este es el bloque de la primera pantalla después del login: la primera pestaña del rol
    fun rutaInicio(): String = pestanas().first()

    companion object {
        //Este es el bloque de todos los roles, en el orden en que se muestran
        val todos: List<Rol> by lazy { listOf(Practicante(), Trabajador(), Lider(), Administrador()) }

        //Este es el bloque que convierte el texto que manda ms-usuarios en el objeto del rol
        fun desde(codigo: String?): Rol = todos.firstOrNull { it.codigo == codigo } ?: Practicante()
    }
}

//Este es el bloque del practicante: registra horas solo en las tareas que le asignan
class Practicante : Rol("PRACTICANTE", "Practicante") {
    override fun descripcion() = "Registra horas en las tareas que le asignan"
}

//Este es el bloque del trabajador: además puede tomar tareas disponibles (open para que el líder herede)
open class Trabajador(codigo: String = "DEV", nombre: String = "Trabajador") : Rol(codigo, nombre) {
    override val puedeTomarTareas = true
    override fun descripcion() = "Registra horas y toma tareas disponibles"
}

//Este es el bloque del líder: hereda todo del trabajador y agrega la pestaña Equipo
class Lider : Trabajador("LEADER", "Líder") {
    override val puedeVerEquipo = true
    override fun descripcion() = "Además revisa las horas de su equipo"
    override fun pestanas() = super.pestanas().dropLast(1) + listOf("equipo", "perfil")
}

//Este es el bloque del administrador: no registra horas, administra las cuentas
class Administrador : Rol("ADMIN", "Administrador") {
    override val puedeRegistrarHoras = false
    override val puedeAdministrarUsuarios = true
    override fun descripcion() = "Administra las cuentas y los roles"
    override fun pestanas() = listOf("usuarios", "perfil")
}
