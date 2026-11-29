package com.habitos.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.habitos.app.data.local.entity.Habito
import com.habitos.app.data.local.entity.Recaida
import com.habitos.app.data.local.entity.Registro
import com.habitos.app.data.local.entity.TipoHabitoConverter

/**
 * Banco SQLite local (arquivo `habitos.db`), acessado pelo Room.
 * Toda mudança de esquema entra como uma [Migration] numerada — nunca
 * `fallbackToDestructiveMigration`, que apagaria o histórico do usuário.
 */
@Database(
    entities = [Habito::class, Registro::class, Recaida::class],
    version = 5,
    exportSchema = true,
)
@TypeConverters(TipoHabitoConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun habitoDao(): HabitoDao

    abstract fun registroDao(): RegistroDao

    abstract fun recaidaDao(): RecaidaDao

    companion object {

        /** Versão 2: dias da semana em que o hábito vale. */
        private val MIGRACAO_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habito ADD COLUMN diasSemana INTEGER NOT NULL DEFAULT 127")
            }
        }

        /** Versão 3: configuração do lembrete (som, vibração, persistência, adiar). */
        private val MIGRACAO_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habito ADD COLUMN persistente INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE habito ADD COLUMN somUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE habito ADD COLUMN vibrar INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE habito ADD COLUMN adiarMinutos INTEGER NOT NULL DEFAULT 10")
            }
        }

        /**
         * Versão 4: o ícone deixou de ser emoji e virou chave de um ícone
         * Material. Os hábitos já criados são convertidos pelo emoji antigo;
         * o que não casar vira o ícone padrão.
         */
        private val MIGRACAO_3_4 = object : Migration(3, 4) {

            private val equivalencias = mapOf(
                "💧" to "agua",
                "📚" to "leitura",
                "🏋️" to "treino",
                "🏃" to "corrida",
                "🧘" to "meditacao",
                "🥗" to "alimentacao",
                "😴" to "sono",
                "💊" to "remedio",
                "🧠" to "estudo",
                "✍️" to "escrita",
                "🎸" to "musica",
                "🚭" to "semFumo",
                "🦷" to "arte",
                "🙏" to "meditacao",
                "💰" to "financas",
                "✅" to "check",
            )

            override fun migrate(db: SupportSQLiteDatabase) {
                equivalencias.forEach { (emoji, chave) ->
                    db.execSQL("UPDATE habito SET icone = ? WHERE icone = ?", arrayOf(chave, emoji))
                }
                val conhecidas = equivalencias.values.distinct()
                val marcadores = conhecidas.joinToString(",") { "?" }
                db.execSQL(
                    "UPDATE habito SET icone = 'check' WHERE icone NOT IN ($marcadores)",
                    conhecidas.toTypedArray(),
                )
            }
        }

        /** Versão 5: hábitos de abstinência (contagem) e o histórico de recaídas. */
        private val MIGRACAO_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habito ADD COLUMN tipo INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE habito ADD COLUMN inicioEm INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE habito ADD COLUMN custoPorDia REAL DEFAULT NULL")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recaida` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `habitoId` INTEGER NOT NULL,
                        `em` INTEGER NOT NULL,
                        `duracaoMs` INTEGER NOT NULL,
                        FOREIGN KEY(`habitoId`) REFERENCES `habito`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_recaida_habitoId` ON `recaida` (`habitoId`)",
                )
            }
        }

        fun criar(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "habitos.db")
                .addMigrations(MIGRACAO_1_2, MIGRACAO_2_3, MIGRACAO_3_4, MIGRACAO_4_5)
                .build()
    }
}
