package com.habitos.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Um registro por hábito por dia cumprido. A ausência da linha significa
 * "não cumprido", então marcar/desmarcar é inserir/apagar.
 */
@Entity(
    tableName = "registro",
    primaryKeys = ["habitoId", "data"],
    foreignKeys = [
        ForeignKey(
            entity = Habito::class,
            parentColumns = ["id"],
            childColumns = ["habitoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("habitoId"), Index("data")],
)
data class Registro(
    val habitoId: Long,
    /** Data no formato ISO (yyyy-MM-dd). */
    val data: String,
    val marcadoEm: Long = System.currentTimeMillis(),
)
