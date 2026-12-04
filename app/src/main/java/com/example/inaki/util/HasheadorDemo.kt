package com.example.inaki.util

import com.example.inaki.dominio.abstracciones.IHasheadorContrasena

class HasheadorDemo : IHasheadorContrasena {
    override fun hashear(clave: String): String = "demo#$clave"

    override fun verificar(clave: String, hash: String): Boolean = hashear(clave) == hash
}
