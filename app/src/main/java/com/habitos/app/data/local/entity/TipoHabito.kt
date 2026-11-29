package com.habitos.app.data.local.entity

import androidx.room.TypeConverter

/**
 * O que o usuário acompanha.
 *
 * O valor numérico vai para o banco e **não pode mudar**; a ordem da enum não
 * é contrato, o [codigo] é.
 */
enum class TipoHabito(val codigo: Int) {
    /** Algo a fazer: marcado dia a dia. */
    HABITO(0),

    /** Algo a evitar: conta o tempo desde que parou (fumar, beber, apostar...). */
    ABSTINENCIA(1),
    ;

    companion object {
        fun de(codigo: Int): TipoHabito = entries.firstOrNull { it.codigo == codigo } ?: HABITO
    }
}

class TipoHabitoConverter {

    @TypeConverter
    fun paraCodigo(tipo: TipoHabito): Int = tipo.codigo

    @TypeConverter
    fun deCodigo(codigo: Int): TipoHabito = TipoHabito.de(codigo)
}
