# 🐾 Proyecto PetShelter - POO en Kotlin

**Estudiante:** [Maylee Gómez Yarce]  
**Fecha:** [31 de julio de 2026]

# 🐾 PetShelter - Sistema de Adopción de Mascotas

## 📖 Descripción del Proyecto

Es un sistema desarrollado en **Kotlin** que simula el funcionamiento de un refugio de mascotas utilizando los principios de la **Programación Orientada a 
Objetos (POO)**.

El programa permite registrar perros y gatos, administrar su estado de salud, calcular el costo mensual de manutención según sus características y 
gestionar el proceso de adopción de manera segura.

Cada mascota pertenece a una especie específica (perro o gato), posee un estado de salud y puede ser adoptada únicamente cuando cumple las condiciones 
establecidas por el refugio. Además, el sistema registra la información del adoptante y genera un resultado de adopción que puede ser exitoso o rechazado, 
indicando claramente el motivo.

Durante el desarrollo se aplican conceptos fundamentales de la Programación Orientada a Objetos como **abstracción, encapsulación, herencia y 
polimorfismo**, además de características propias de Kotlin como **Data Class, Enum Class, Sealed Class y Object (Singleton)**, logrando un 
código organizado, reutilizable y fácil de mantener.

---

# 🧠 Preguntas de Reflexión sobre la POO en Kotlin

## 1. ¿Por qué usamos una clase abstracta `Mascota` en lugar de una clase normal?

Se utiliza una **clase abstracta** porque representa un concepto general de una mascota, pero **no existe una mascota sin especie**. En la vida real 
siempre se trata de un perro, un gato u otro animal específico, por lo que no tendría sentido crear un objeto únicamente de tipo `Mascota`.

En el código, la clase abstracta reúne los atributos y comportamientos que todas las mascotas comparten, como:

- `id`
- `nombre`
- `edad`
- `estadoSalud`
- `actualizarEdad()`
- `cambiarEstadoSalud()`

Sin embargo, existen comportamientos que dependen de cada especie. Por ejemplo:

- Un perro hace "Guau".
- Un gato hace "Miau".
- Cada uno tiene un costo de manutención diferente.

Por esta razón se declararon los métodos abstractos:

```kotlin
abstract fun hacerSonido(): String
abstract fun calcularCostoManutencionMensual(): Double
```

Al ser métodos abstractos, Kotlin obliga a que todas las clases hijas (`Perro` y `Gato`) implementen su propia versión.

Esto aporta varias ventajas:

- Evita crear objetos incompletos.
- Obliga a mantener una estructura común.
- Facilita agregar nuevas especies en el futuro sin modificar el diseño existente.

En conclusión, la clase abstracta funciona como un modelo general del cual heredan todas las mascotas específicas.

---

## 2. ¿Cómo ayudó la Encapsulación (`protected set`) a proteger el estado de salud de los animales?

La encapsulación consiste en **proteger la información interna de un objeto**, permitiendo controlar cómo puede ser modificada.

En este proyecto se utilizó:

```kotlin
var estadoSalud: EstadoSalud = estadoSaludInicial
    protected set
```

Esto significa que:

- Cualquier clase puede consultar el estado de salud.
- Solo la propia clase `Mascota` y sus clases hijas pueden modificarlo.

El cambio únicamente puede hacerse mediante:

```kotlin
fun cambiarEstadoSalud(nuevoEstado: EstadoSalud) {
    this.estadoSalud = nuevoEstado
}
```

Gracias a este diseño, el programa mantiene reglas de negocio claras.

Si cualquier parte del código pudiera escribir:

```kotlin
mascota.estadoSalud = EstadoSalud.ADOPTADO
```

podrían ocurrir muchos errores, por ejemplo:

- Adoptar una mascota que sigue enferma.
- Cambiar el estado accidentalmente.
- Saltarse las validaciones del refugio.
- Generar inconsistencias en el inventario.

Al encapsular la variable, todos los cambios pasan por un único punto de control, haciendo que el sistema sea más seguro, confiable y fácil de mantener.

---

## 3. ¿De qué manera el Polimorfismo simplificó el cálculo del costo de manutención mensual en el refugio?

El **polimorfismo** permite tratar objetos diferentes como si fueran del mismo tipo.

En este caso, tanto `Perro` como `Gato` heredan de `Mascota`, pero cada uno implementa de manera distinta el método:

```kotlin
override fun calcularCostoManutencionMensual(): Double
```

En la clase `Perro`:

```kotlin
override fun calcularCostoManutencionMensual(): Double {
    return when (tamanoRaza.lowercase()) {
        "grande" -> 80.0
        "mediana" -> 50.0
        else -> 30.0
    }
}
```

Mientras que en la clase `Gato`:

```kotlin
override fun calcularCostoManutencionMensual(): Double {
    return if (esIndoor) 40.0 else 25.0
}
```

Cuando el refugio recorre todas las mascotas:

```kotlin
for (m in listaMascotas) {
    println(m.calcularCostoManutencionMensual())
}
```

No necesita preguntar si el objeto es un perro o un gato mediante múltiples condiciones.

Sin polimorfismo habría sido necesario escribir algo como:

```kotlin
if (m is Perro) {
    ...
} else if (m is Gato) {
    ...
}
```

Y conforme aumentaran las especies, el código crecería innecesariamente.

Gracias al polimorfismo, basta con llamar al mismo método y Kotlin ejecuta automáticamente la versión correspondiente según el tipo real del objeto.

Esto hace que el código sea más limpio, reutilizable y fácil de ampliar.

---

## 4. ¿Qué ventajas ofreció la `Sealed Class` (`ResultadoAdopcion`) en lugar de usar un simple `String` o un número de error?

La **Sealed Class** permite representar un conjunto limitado y conocido de resultados posibles.

En este proyecto existen únicamente dos resultados:

- `ResultadoAdopcion.Exito`
- `ResultadoAdopcion.Rechazado`

Cada uno almacena información diferente.

El resultado exitoso guarda:

- La mascota adoptada.
- El adoptante.
- El código del contrato.

Mientras que el resultado rechazado almacena únicamente el motivo del rechazo.

Si se hubiera utilizado un simple `String`, podrían aparecer mensajes como:

```text
"ok"
"error"
"rechazado"
```

Estos valores podrían escribirse de distintas maneras, generar errores o resultar ambiguos.

Con la Sealed Class, Kotlin conoce todas las posibilidades existentes.

Por eso el siguiente `when` es completamente seguro:

```kotlin
when(resultado){
    is ResultadoAdopcion.Exito -> { ... }
    is ResultadoAdopcion.Rechazado -> { ... }
}
```

Si en el futuro se agregara un nuevo resultado, por ejemplo:

```kotlin
ResultadoAdopcion.EnRevision
```

Kotlin advertiría que el `when` debe actualizarse para contemplar el nuevo caso.

Esto evita errores, mejora la seguridad del código y permite almacenar información específica para cada tipo de resultado.

---

## 5. ¿Por qué el refugio se diseñó utilizando un `object` (Singleton)?

El refugio representa una única entidad dentro del sistema.

Por esta razón fue creado utilizando:

```kotlin
object RefugioCentral
```

En Kotlin, un `object` implementa automáticamente el patrón **Singleton**, lo que significa que solo existe una instancia durante toda la ejecución 
del programa.

Esto garantiza que:

- Todas las mascotas se registren en un único inventario.
- Todos los usuarios consulten la misma información.
- No existan copias diferentes del refugio.

Si en lugar de un Singleton se hubiera utilizado una clase normal:

```kotlin
class RefugioCentral
```

Cada parte del programa podría crear su propio refugio:

```kotlin
val refugio1 = RefugioCentral()
val refugio2 = RefugioCentral()
```

Cada instancia tendría una lista diferente de mascotas, provocando problemas como:

- Inventarios distintos.
- Adopciones duplicadas.
- Información inconsistente.
- Mayor consumo de memoria.

Gracias al patrón Singleton, todas las operaciones trabajan sobre el mismo inventario compartido, garantizando que el estado del refugio sea único y 
consistente durante toda la ejecución del programa.

En conclusión, el uso de `object` fue la mejor decisión porque el sistema necesita administrar un único refugio centralizado accesible desde cualquier 
parte del programa.