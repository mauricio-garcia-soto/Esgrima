package com.esgrima.app.model

import kotlinx.serialization.Serializable

enum class Modalidad { ESPADA, FLORETE, SABLE }
enum class Genero { MASCULINO, FEMENINO, OTRO }

@Serializable
data class Tirador(
    val id: Int,
    val nombre: String,
    val apellidos: String,
    val genero: String = "masculino",
    val edad: Int = 0,
    val numeroFederado: Int,
    val club: String,
    val pais: String = "España",
    val modalidad: String // "espada", "florete", "sable"
)

@Serializable
data class Arbitro(
    val id: Int,
    val nombre: String,
    val apellidos: String,
    val numeroFederado: Int,
    val club: String,
    val modalidades: List<String> // puede arbitrar varias
)

@Serializable
data class Asalto(
    val id: Int,
    val tirador1Id: Int,
    val tirador2Id: Int,
    var tocadosTirador1: Int = 0,
    var tocadosTirador2: Int = 0,
    var finalizado: Boolean = false
)
enum class RolUsuario {
    ADMIN,       // crear/editar
    ARBITRO,     // solo introducir resultados
    ESPECTADOR   // solo ver
}

@Serializable
data class Poule(
    val id: Int,
    val nombre: String, // "Poule 1", "Poule 2"...
    val tiradorIds: List<Int>,
    val arbitroId: Int?,
    val pista: String = "",
    val asaltos: MutableList<Asalto> = mutableListOf()
)

@Serializable
data class ResultadoTirador(
    val tiradorId: Int,
    val victorias: Int,
    val derrotas: Int,
    val tocadosDados: Int,
    val tocadosRecibidos: Int,
    val indice: Int // victorias - derrotas
)

@Serializable
data class AsaltoTablelon(
    val id: Int,
    val ronda: Int, // 1/8, 1/4, 1/2, final
    val tirador1Id: Int?,
    val tirador2Id: Int?,
    var tocadosTirador1: Int = 0,
    var tocadosTirador2: Int = 0,
    var ganadorId: Int? = null,
    var finalizado: Boolean = false
)

@Serializable
data class Competicion(
    val id: Int = 1,
    val nombre: String,
    val entidadOrganizadora: String,
    val fecha: String,
    val lugar: String,
    val modalidad: String,
    val tiradores: MutableList<Tirador> = mutableListOf(),
    val arbitros: MutableList<Arbitro> = mutableListOf(),
    val poules: MutableList<Poule> = mutableListOf(),
    val tablonAsaltos: MutableList<AsaltoTablelon> = mutableListOf(),
    var fase: FaseCompeticion = FaseCompeticion.CONFIGURACION
)

enum class FaseCompeticion {
    CONFIGURACION,
    POULES,
    TABLON,
    FINALIZADA
}
