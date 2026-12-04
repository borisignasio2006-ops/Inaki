package com.example.inaki.util

/**
 * Representa el resultado envuelto de una operación que puede tener éxito con datos o fallar con un mensaje de error.
 * @param T Tipo de datos exitosos.
 */
sealed class Resultado<out T> {
    /**
     * Operación exitosa con los [datos] obtenidos.
     */
    data class Exito<out T>(val datos: T) : Resultado<T>()

    /**
     * Operación fallida con un [mensaje] descriptivo del error.
     */
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
