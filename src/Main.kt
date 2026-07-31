import java.util.UUID

    // 1. Enum para los estados de salud posibles de una mascota
    enum class EstadoSalud(val descripcion: String) {
        EXCELENTE("La mascota está lista para adopción inmediata"),
        EN_TRATAMIENTO("La mascota requiere atención médica antes de ir a casa"),
        ADOPTADO("La mascota ya cuenta con un hogar feliz")
    }

    // 2. Data class para registrar a los adoptantes de forma inmutable
    data class Adoptante(
        val id: String = UUID.randomUUID().toString().take(6), // Genera un ID corto automático
        val nombre: String,
        val telefono: String,
        val tieneExperienciaPrevia: Boolean
    )


    // Clase abstracta: Sirve de base pero NO se puede instanciar directamente
    abstract class Mascota(
        val id: String,
        val nombre: String,
        var edad: Int,
        estadoSaludInicial: EstadoSalud
    ) {
        // Encapsulación: El estado de salud se puede LEER públicamente,
        // pero SOLO se puede MODIFICAR dentro de esta clase o sus hijas.
        var estadoSalud: EstadoSalud = estadoSaludInicial
            protected set

        // Método concreto: Compartido exactamente igual por todas las mascotas
        fun actualizarEdad() {
            edad++
            println("🎂 ¡Feliz cumpleaños $nombre! Ahora tiene $edad años.")
        }

        fun cambiarEstadoSalud(nuevoEstado: EstadoSalud) {
            this.estadoSalud = nuevoEstado
            println("🏥 El estado médico de $nombre cambió a: ${nuevoEstado.descripcion}")
        }

        // Métodos Abstractos: OBLIGAN a que cada animal defina su propio comportamiento
        abstract fun hacerSonido(): String
        abstract fun calcularCostoManutencionMensual(): Double
    }


    // Subclase 1: Perro hereda de Mascota
    class Perro(
        id: String,
        nombre: String,
        edad: Int,
        estadoSalud: EstadoSalud,
        val tamanoRaza: String // "Pequeña", "Mediana", "Grande"
    ) : Mascota(id, nombre, edad, estadoSalud) {

        override fun hacerSonido(): String {
            return "🐶 ¡Guau! ¡Guau!"
        }

        override fun calcularCostoManutencionMensual(): Double {
            // Los perros grandes consumen más alimento
            return when (tamanoRaza.lowercase()) {
                "grande" -> 80.0
                "mediana" -> 50.0
                else -> 30.0
            }
        }
    }

    // Subclase 2: Gato hereda de Mascota
    class Gato(
        id: String,
        nombre: String,
        edad: Int,
        estadoSalud: EstadoSalud,
        val esIndoor: Boolean // Si vive 100% dentro de casa
    ) : Mascota(id, nombre, edad, estadoSalud) {

        override fun hacerSonido(): String {
            return "🐱 ¡Miau miau!"
        }

        override fun calcularCostoManutencionMensual(): Double {
            // Los gatos tienen un costo base de alimento y arena
            return if (esIndoor) 40.0 else 25.0
        }
    }


    // 1. Sealed Class para representar las respuestas del proceso de adopción
    sealed class ResultadoAdopcion {
        data class Exito(val mascota: Mascota, val adoptante: Adoptante, val codigoContrato: String) :
            ResultadoAdopcion()

        data class Rechazado(val motivo: String) : ResultadoAdopcion()
    }

    // 2. Interfaz que define la capacidad de ser adoptado
    interface Adoptable {
        fun procesarAdopcion(adoptante: Adoptante): ResultadoAdopcion
    }


    object RefugioCentral {
        val nombreRefugio = "Refugio Huellitas de Amor 🐾"
        private val listaMascotas = mutableListOf<Mascota>()

        fun registrarMascota(mascota: Mascota) {
            listaMascotas.add(mascota)
            println("📥 Mascota '${mascota.nombre}' registrada en el inventario del refugio.")
        }

        fun mostrarInventario() {
            println("\n==========================================")
            println("📋 INVENTARIO ACTUAL DE $nombreRefugio")
            println("==========================================")
            if (listaMascotas.isEmpty()) {
                println("El refugio está vacío en este momento.")
                return
            }

            for (m in listaMascotas) {
                println("• [ID: ${m.id}] ${m.nombre} (${m.javaClass.simpleName}) | Edad: ${m.edad} años | Salud: ${m.estadoSalud}")
                println("  Sonido: ${m.hacerSonido()} | Costo mensual: $${m.calcularCostoManutencionMensual()}")
            }
            println("==========================================\n")
        }

        fun intentarAdopcion(mascotaId: String, adoptante: Adoptante): ResultadoAdopcion {
            val mascota = listaMascotas.find { it.id == mascotaId }

            if (mascota == null) {
                return ResultadoAdopcion.Rechazado("La mascota con ID $mascotaId no existe.")
            }

            if (mascota.estadoSalud == EstadoSalud.EN_TRATAMIENTO) {
                return ResultadoAdopcion.Rechazado("La mascota '${mascota.nombre}' está en tratamiento médico y aún no puede ser adoptada.")
            }

            if (mascota.estadoSalud == EstadoSalud.ADOPTADO) {
                return ResultadoAdopcion.Rechazado("La mascota '${mascota.nombre}' ya fue adoptada previamente.")
            }

            // Si pasa las validaciones, se aprueba la adopción
            mascota.cambiarEstadoSalud(EstadoSalud.ADOPTADO)
            val codigo = "CONTRATO-${UUID.randomUUID().toString().take(5).uppercase()}"
            return ResultadoAdopcion.Exito(mascota, adoptante, codigo)
        }
    }


    fun main() {
        println("🌟 BIENVENIDO AL SISTEMA DE ADOPCIÓN DE MASCOTAS 🌟")

        // 1. Crear algunas mascotas
        val p1 = Perro("P01", "Firulais", 3, EstadoSalud.EXCELENTE, tamanoRaza = "Grande")
        val g1 = Gato("G01", "Michi", 2, EstadoSalud.EN_TRATAMIENTO, esIndoor = true)
        val p2 = Perro("P02", "Bobi", 1, EstadoSalud.EXCELENTE, tamanoRaza = "Pequeña")

        // 2. Registrar mascotas en el Singleton RefugioCentral
        RefugioCentral.registrarMascota(p1)
        RefugioCentral.registrarMascota(g1)
        RefugioCentral.registrarMascota(p2)

        // 3. Mostrar inventario inicial
        RefugioCentral.mostrarInventario()

        // 4. Crear un adoptante
        val cliente = Adoptante(nombre = "Maria Lopez", telefono = "555-1234", tieneExperienciaPrevia = true)
        println("👤 Adoptante registrado: ${cliente.nombre}")

        // 5. Intento 1: Intentar adoptar a un gato que está en tratamiento médico
        println("\n--- Intento de Adopción 1 (Gato en tratamiento) ---")
        val resultado1 = RefugioCentral.intentarAdopcion("G01", cliente)
        procesarResultado(resultado1)

        // 6. Intento 2: Intentar adoptar a un perro listo para adopción
        println("\n--- Intento de Adopción 2 (Perro excelente salud) ---")
        val resultado2 = RefugioCentral.intentarAdopcion("P01", cliente)
        procesarResultado(resultado2)

        // 7. Mostrar inventario actualizado
        RefugioCentral.mostrarInventario()
    }

    // Función auxiliar para procesar la Sealed Class con 'when'
    fun procesarResultado(resultado: ResultadoAdopcion) {
        when (resultado) {
            is ResultadoAdopcion.Exito -> {
                println("🎉 ¡ADOPCIÓN APROBADA!")
                println("   Mascota: ${resultado.mascota.nombre}")
                println("   Adoptante: ${resultado.adoptante.nombre}")
                println("   Código de Contrato: ${resultado.codigoContrato}")
            }

            is ResultadoAdopcion.Rechazado -> {
                println("❌ ADOPCIÓN RECHAZADA")
                println("   Motivo: ${resultado.motivo}")
            }
        }
    }