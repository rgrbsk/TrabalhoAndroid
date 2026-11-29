package com.habitos.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Um hábito e a configuração do seu lembrete.
 *
 * A entidade é também o modelo usado pela interface: o app é pequeno e offline,
 * então uma camada extra de mapeamento só acrescentaria código sem ganho.
 */
@Entity(tableName = "habito")
data class Habito(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    /**
     * Chave do ícone (ver `ui.tema.IconesHabito`). O banco guarda a chave, não
     * o desenho; chave desconhecida cai no ícone padrão.
     */
    val icone: String = ICONE_PADRAO,
    /** Cor em ARGB. */
    val cor: Int,
    /**
     * Dias da semana em que o hábito vale, como máscara de bits
     * (bit 0 = segunda ... bit 6 = domingo). 127 = todos os dias.
     */
    @ColumnInfo(defaultValue = "127")
    val diasSemana: Int = TODOS_OS_DIAS,

    // --- Tipo ---
    /** [TipoHabito.HABITO] marca o dia; [TipoHabito.ABSTINENCIA] conta o tempo limpo. */
    @ColumnInfo(defaultValue = "0")
    val tipo: TipoHabito = TipoHabito.HABITO,
    /** Início do período de abstinência em curso (epoch millis). */
    @ColumnInfo(defaultValue = "0")
    val inicioEm: Long = 0,
    /** Quanto o vício custava por dia, para mostrar a economia. Opcional. */
    @ColumnInfo(defaultValue = "NULL")
    val custoPorDia: Double? = null,

    // --- Lembrete ---
    val lembreteAtivo: Boolean = false,
    val lembreteHora: Int = 8,
    val lembreteMinuto: Int = 0,
    /** Notificação fixa, que não some até o hábito ser marcado. */
    @ColumnInfo(defaultValue = "0")
    val persistente: Boolean = false,
    /** URI do som; null = som padrão do sistema; [SILENCIO] = sem som. */
    @ColumnInfo(defaultValue = "NULL")
    val somUri: String? = null,
    @ColumnInfo(defaultValue = "1")
    val vibrar: Boolean = true,
    /** Minutos do botão "Adiar" da notificação. */
    @ColumnInfo(defaultValue = "10")
    val adiarMinutos: Int = 10,

    val arquivado: Boolean = false,
    val criadoEm: Long = System.currentTimeMillis(),
) {
    val horarioFormatado: String
        get() = "%02d:%02d".format(lembreteHora, lembreteMinuto)

    val ehAbstinencia: Boolean get() = tipo == TipoHabito.ABSTINENCIA

    /** Início efetivo: hábitos antigos não tinham a coluna. */
    val inicioEfetivo: Long get() = if (inicioEm > 0) inicioEm else criadoEm

    /** Hábito sem restrição de dia (ou com a máscara vazia, tratada como diária). */
    val diario: Boolean
        get() = diasSemana == TODOS_OS_DIAS || diasSemana == 0

    fun agendadoEm(dia: DayOfWeek): Boolean = diario || (diasSemana and mascara(dia)) != 0

    fun agendadoEm(data: LocalDate): Boolean = agendadoEm(data.dayOfWeek)

    val criadoEmData: LocalDate
        get() = Instant.ofEpochMilli(criadoEm).atZone(ZoneId.systemDefault()).toLocalDate()

    /** "Todo dia" ou "Seg, Qua, Sex". */
    val diasFormatados: String
        get() = if (diario) {
            "Todo dia"
        } else {
            DIAS_ORDENADOS.filter { agendadoEm(it) }.joinToString(", ") { sigla(it) }
        }

    /**
     * Identifica a configuração de som/vibração. O Android guarda som e vibração
     * no canal, e um canal existente nunca muda: quando a assinatura muda, o app
     * troca de canal.
     */
    val assinaturaDoCanal: String
        get() = listOf(somUri.orEmpty(), vibrar).joinToString("|").hashCode().toUInt().toString(16)

    companion object {
        const val TODOS_OS_DIAS = 127

        const val ICONE_PADRAO = "check"

        /** Valor de [somUri] que significa "sem som". */
        const val SILENCIO = "silencio"

        /** Semana começando no domingo, como é usual no Brasil. */
        val DIAS_ORDENADOS: List<DayOfWeek> = listOf(
            DayOfWeek.SUNDAY,
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
        )

        fun mascara(dia: DayOfWeek): Int = 1 shl (dia.value - 1)

        fun sigla(dia: DayOfWeek): String = when (dia) {
            DayOfWeek.MONDAY -> "Seg"
            DayOfWeek.TUESDAY -> "Ter"
            DayOfWeek.WEDNESDAY -> "Qua"
            DayOfWeek.THURSDAY -> "Qui"
            DayOfWeek.FRIDAY -> "Sex"
            DayOfWeek.SATURDAY -> "Sáb"
            DayOfWeek.SUNDAY -> "Dom"
        }
    }
}
