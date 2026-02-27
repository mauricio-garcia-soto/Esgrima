package com.esgrima.app.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Tiradores : Screen("tiradores")
    object TiradorDetalle : Screen("tirador/{id}") {
        fun withId(id: Int) = "tirador/$id"
    }
    object TiradorForm : Screen("tirador_form?id={id}") {
        fun nuevo() = "tirador_form?id=-1"
        fun editar(id: Int) = "tirador_form?id=$id"
    }
    object Arbitros : Screen("arbitros")
    object ArbitroForm : Screen("arbitro_form?id={id}") {
        fun nuevo() = "arbitro_form?id=-1"
        fun editar(id: Int) = "arbitro_form?id=$id"
    }
    object Competicion : Screen("competicion")
    object CompeticionForm : Screen("competicion_form")
    object Poules : Screen("poules")
    object PouleDetalle : Screen("poule/{id}") {
        fun withId(id: Int) = "poule/$id"
    }
    object Clasificacion : Screen("clasificacion")
    object Tablon : Screen("tablon")
}
