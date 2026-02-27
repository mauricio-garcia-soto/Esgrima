package com.esgrima.app.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.esgrima.app.model.*

object AppState {

    // --- Sesión ---
    val usuarioActual = mutableStateOf<String?>(null)
    val rolActual = mutableStateOf<RolUsuario?>(null)

    private val usuarios = mapOf(
        "admin"      to Pair("1234",  RolUsuario.ADMIN),
        "arbitro"    to Pair("0000",  RolUsuario.ARBITRO),
        "espectador" to Pair("1111",  RolUsuario.ESPECTADOR)
    )

    fun login(usuario: String, password: String): Boolean {
        val datos = usuarios[usuario.trim().lowercase()]
        return if (datos != null && datos.first == password.trim()) {
            usuarioActual.value = usuario
            rolActual.value = datos.second
            true
        } else false
    }

    fun logout() {
        usuarioActual.value = null
        rolActual.value = null
    }

    fun puedeAdministrar() = rolActual.value == RolUsuario.ADMIN
    fun puedeEscribirResultados() = rolActual.value == RolUsuario.ADMIN || rolActual.value == RolUsuario.ARBITRO

    // --- Tiradores y Árbitros (globales) ---
    val tiradores = mutableStateListOf<Tirador>().also { it.addAll(tiradorEjemplo()) }
    val arbitros = mutableStateListOf<Arbitro>().also { it.addAll(arbitrosEjemplo()) }

    // --- Competiciones (múltiples) ---
    val competiciones = mutableStateListOf<Competicion>()
    val competicionActual = mutableStateOf<Competicion?>(null)

    private var nextCompId = 1
    private var nextTiradorId = 100
    private var nextArbitroId = 100
    private var nextPouleId = 1
    private var nextAsaltoId = 1

    fun addTirador(tirador: Tirador): Tirador {
        val nuevo = tirador.copy(id = nextTiradorId++)
        tiradores.add(nuevo)
        return nuevo
    }
    fun removeTirador(id: Int) { tiradores.removeAll { it.id == id } }
    fun updateTirador(tirador: Tirador) {
        val idx = tiradores.indexOfFirst { it.id == tirador.id }
        if (idx >= 0) tiradores[idx] = tirador
    }

    fun addArbitro(arbitro: Arbitro): Arbitro {
        val nuevo = arbitro.copy(id = nextArbitroId++)
        arbitros.add(nuevo)
        return nuevo
    }
    fun removeArbitro(id: Int) { arbitros.removeAll { it.id == id } }

    fun crearCompeticion(competicion: Competicion): Competicion {
        val nueva = competicion.copy(id = nextCompId++)
        nueva.tiradores.addAll(tiradores)
        nueva.arbitros.addAll(arbitros)
        competiciones.add(nueva)
        return nueva
    }

    fun seleccionarCompeticion(id: Int) {
        competicionActual.value = competiciones.find { it.id == id }
    }

    fun eliminarCompeticion(id: Int) {
        competiciones.removeAll { it.id == id }
        if (competicionActual.value?.id == id) competicionActual.value = null
    }

    fun generarPoules(numPoules: Int) {
        val comp = competicionActual.value ?: return
        comp.poules.clear()
        nextPouleId = 1
        val tiradoresBarajados = comp.tiradores.shuffled()
        val poules = Array(numPoules) { i ->
            Poule(id = nextPouleId++, nombre = "Poule ${i + 1}",
                tiradorIds = mutableListOf(), arbitroId = null)
        }
        tiradoresBarajados.forEachIndexed { index, tirador ->
            (poules[index % numPoules].tiradorIds as MutableList).add(tirador.id)
        }
        poules.forEach { poule ->
            val ids = poule.tiradorIds
            for (i in ids.indices) {
                for (j in i + 1 until ids.size) {
                    poule.asaltos.add(Asalto(id = nextAsaltoId++,
                        tirador1Id = ids[i], tirador2Id = ids[j]))
                }
            }
            comp.poules.add(poule)
        }
        comp.fase = FaseCompeticion.POULES
        val idx = competiciones.indexOfFirst { it.id == comp.id }
        if (idx >= 0) competiciones[idx] = comp
    }

    fun actualizarResultadoAsalto(pouleId: Int, asaltoId: Int, tocados1: Int, tocados2: Int) {
        val comp = competicionActual.value ?: return
        val poule = comp.poules.find { it.id == pouleId } ?: return
        val asaltoIdx = poule.asaltos.indexOfFirst { it.id == asaltoId }
        if (asaltoIdx >= 0) {
            poule.asaltos[asaltoIdx] = poule.asaltos[asaltoIdx].copy(
                tocadosTirador1 = tocados1, tocadosTirador2 = tocados2, finalizado = true)
        }
    }

    fun calcularClasificacionPoules(): List<ResultadoTirador> {
        val comp = competicionActual.value ?: return emptyList()
        val resultados = mutableMapOf<Int, ResultadoTirador>()
        comp.tiradores.forEach { t -> resultados[t.id] = ResultadoTirador(t.id, 0, 0, 0, 0, 0) }
        comp.poules.forEach { poule ->
            poule.asaltos.filter { it.finalizado }.forEach { asalto ->
                val r1 = resultados[asalto.tirador1Id] ?: return@forEach
                val r2 = resultados[asalto.tirador2Id] ?: return@forEach
                val gana1 = asalto.tocadosTirador1 > asalto.tocadosTirador2
                resultados[asalto.tirador1Id] = r1.copy(
                    victorias = r1.victorias + if (gana1) 1 else 0,
                    derrotas = r1.derrotas + if (!gana1) 1 else 0,
                    tocadosDados = r1.tocadosDados + asalto.tocadosTirador1,
                    tocadosRecibidos = r1.tocadosRecibidos + asalto.tocadosTirador2,
                    indice = r1.indice + asalto.tocadosTirador1 - asalto.tocadosTirador2)
                resultados[asalto.tirador2Id] = r2.copy(
                    victorias = r2.victorias + if (!gana1) 1 else 0,
                    derrotas = r2.derrotas + if (gana1) 1 else 0,
                    tocadosDados = r2.tocadosDados + asalto.tocadosTirador2,
                    tocadosRecibidos = r2.tocadosRecibidos + asalto.tocadosTirador1,
                    indice = r2.indice + asalto.tocadosTirador2 - asalto.tocadosTirador1)
            }
        }
        return resultados.values.sortedWith(
            compareByDescending<ResultadoTirador> { it.victorias }
                .thenByDescending { it.indice }.thenByDescending { it.tocadosDados })
    }

    fun generarTablon() {
        val comp = competicionActual.value ?: return
        val clasificacion = calcularClasificacionPoules()
        val total = clasificacion.size
        val tamTablon = when { total <= 8 -> 8; total <= 16 -> 16; total <= 32 -> 32; else -> 64 }
        comp.tablonAsaltos.clear()
        nextAsaltoId = 500
        val clasificados = clasificacion.take(tamTablon)
        val mitad = tamTablon / 2
        for (i in 0 until mitad) {
            comp.tablonAsaltos.add(AsaltoTablelon(
                id = nextAsaltoId++, ronda = 1,
                tirador1Id = clasificados.getOrNull(i)?.tiradorId,
                tirador2Id = clasificados.getOrNull(tamTablon - 1 - i)?.tiradorId))
        }
        comp.fase = FaseCompeticion.TABLON
        val idx = competiciones.indexOfFirst { it.id == comp.id }
        if (idx >= 0) competiciones[idx] = comp
    }

    fun actualizarResultadoTablon(asaltoId: Int, tocados1: Int, tocados2: Int) {
        val comp = competicionActual.value ?: return
        val idx = comp.tablonAsaltos.indexOfFirst { it.id == asaltoId }
        if (idx < 0) return
        val asalto = comp.tablonAsaltos[idx]
        val ganadorId = if (tocados1 > tocados2) asalto.tirador1Id else asalto.tirador2Id
        comp.tablonAsaltos[idx] = asalto.copy(
            tocadosTirador1 = tocados1, tocadosTirador2 = tocados2,
            ganadorId = ganadorId, finalizado = true)

        val rondaActual = comp.tablonAsaltos[idx].ronda
        val asaltosRonda = comp.tablonAsaltos.filter { it.ronda == rondaActual }
        if (asaltosRonda.all { it.finalizado }) {
            val ganadores = asaltosRonda.mapNotNull { it.ganadorId }
            if (ganadores.size == 1) {
                comp.fase = FaseCompeticion.FINALIZADA
            } else {
                val siguienteRonda = rondaActual + 1
                for (i in ganadores.indices step 2) {
                    comp.tablonAsaltos.add(AsaltoTablelon(
                        id = nextAsaltoId++, ronda = siguienteRonda,
                        tirador1Id = ganadores.getOrNull(i),
                        tirador2Id = ganadores.getOrNull(i + 1)))
                }
            }
            val compIdx = competiciones.indexOfFirst { it.id == comp.id }
            if (compIdx >= 0) competiciones[compIdx] = comp
        }
    }

    fun nombreRonda(ronda: Int, tamInicial: Int): String {
        val tiradores = tamInicial / Math.pow(2.0, (ronda - 1).toDouble()).toInt()
        return when (tiradores) {
            2 -> "Final"
            4 -> "Semifinales"
            8 -> "Cuartos de final"
            else -> "Ronda de $tiradores"
        }
    }

    private fun tiradorEjemplo() = listOf(
        Tirador(1, "Juan", "Ramirez", "masculino", 24, 2001, "Sala de Armas del Ejercito", "España", "espada"),
        Tirador(2, "Carlos", "Gomez", "masculino", 22, 2034, "Sala de Armas del Ejercito", "España", "espada"),
        Tirador(3, "Maria", "Ramirez", "femenino", 18, 2101, "Club de Esgrima Valencia", "España", "florete"),
        Tirador(4, "Juan", "Rodriguez", "masculino", 45, 1015, "Club de Esgrima Valencia", "España", "espada"),
        Tirador(5, "Juan", "Random", "masculino", 42, 1021, "Club de Esgrima Valencia", "España", "sable"),
        Tirador(6, "Pepa", "Conill", "femenino", 26, 2901, "Club de Esgrima Valencia", "España", "florete"),
        Tirador(7, "Francisco", "Clausell", "masculino", 34, 3010, "Real Club de Esgrima Madrid", "España", "espada"),
        Tirador(8, "Pablo", "Blanco", "masculino", 28, 2501, "Club de Esgrima Valencia", "España", "espada"),
        Tirador(9, "Paz", "Gonzalez", "femenino", 21, 2231, "Club de Esgrima Tarragona", "España", "sable"),
        Tirador(10, "Juanito", "Palotes", "masculino", 29, 2198, "Club de Esgrima Valencia", "España", "espada"),
        Tirador(11, "Rodrigo", "Rodriguez", "masculino", 64, 21, "Sala de Armas del Ejercito", "España", "sable"),
    )

    private fun arbitrosEjemplo() = listOf(
        Arbitro(1, "Juan", "Ramirez", 2001, "Club de Esgrima Valencia", listOf("espada", "sable", "florete")),
        Arbitro(2, "Juan", "Ramos", 2317, "Club de Esgrima Valencia", listOf("espada", "sable", "florete")),
        Arbitro(3, "Maria", "Ramirez", 2101, "Club de Esgrima Alicante", listOf("espada", "sable", "florete")),
    )
}