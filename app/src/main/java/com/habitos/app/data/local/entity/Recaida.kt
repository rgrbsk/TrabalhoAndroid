package com.habitos.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Uma recaída encerra o período de abstinência em curso.
 *
 * A duração do período encerrado é gravada aqui, e não recalculada depois: é o
 * que torna o recorde confiável mesmo se o usuário editar a data de início.
 */
@Entity(
    tableName = "recaida",
    foreignKeys = [
        ForeignKey(
            entity = Habito::class,
            parentColumns = ["id"],
            childColumns = ["habitoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("habitoId")],
)
data class Recaida(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitoId: Long,
    /** Quando a recaída aconteceu. */
    val em: Long,
    /** Quanto durou o período que acabou de ser encerrado, em milissegundos. */
    val duracaoMs: Long,
)
