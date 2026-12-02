package com.example.conservacionambiental.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.conservacionambiental.data.dao.ActividadDao
import com.example.conservacionambiental.data.dao.AmenazaDao
import com.example.conservacionambiental.data.dao.AreaDao
import com.example.conservacionambiental.data.dao.EspecieDao
import com.example.conservacionambiental.data.dao.MonitoreoDao
import com.example.conservacionambiental.data.dao.PersonalDao
import com.example.conservacionambiental.data.dao.RegistroEspecieDao
import com.example.conservacionambiental.data.model.Actividad
import com.example.conservacionambiental.data.model.Amenaza
import com.example.conservacionambiental.data.model.Area
import com.example.conservacionambiental.data.model.Especie
import com.example.conservacionambiental.data.model.Monitoreo
import com.example.conservacionambiental.data.model.Personal
import com.example.conservacionambiental.data.model.RegistroEspecie

@Database(
    entities = [
        Area::class,
        Monitoreo::class,
        Amenaza::class,
        Especie::class,
        RegistroEspecie::class,
        Personal::class,
        Actividad::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun areaDao(): AreaDao

    abstract fun monitoreoDao(): MonitoreoDao

    abstract fun amenazaDao(): AmenazaDao

    abstract fun especieDao(): EspecieDao

    abstract fun registroEspecieDao(): RegistroEspecieDao

    abstract fun personalDao(): PersonalDao

    abstract fun actividadDao(): ActividadDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS monitoreos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        areaId INTEGER NOT NULL,
                        fecha TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        resultado TEXT NOT NULL,
                        FOREIGN KEY(areaId)
                            REFERENCES areas(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_monitoreos_areaId ON monitoreos(areaId)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS amenazas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tipo TEXT NOT NULL,
                        descripcion TEXT NOT NULL,
                        nivelRiesgo TEXT NOT NULL,
                        fechaReporte TEXT NOT NULL,
                        idArea INTEGER NOT NULL,
                        FOREIGN KEY(idArea)
                            REFERENCES areas(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_amenazas_idArea ON amenazas(idArea)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS especies (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nombreCientifico TEXT NOT NULL,
                        nombreComun TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        estadoConservacion TEXT NOT NULL,
                        descripcion TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS registros_especie (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        areaId INTEGER NOT NULL,
                        especieId INTEGER NOT NULL,
                        cantidadEstimada INTEGER NOT NULL,
                        fechaRegistro TEXT NOT NULL,
                        FOREIGN KEY(areaId)
                            REFERENCES areas(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT,
                        FOREIGN KEY(especieId)
                            REFERENCES especies(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_registros_especie_areaId ON registros_especie(areaId)"
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_registros_especie_especieId ON registros_especie(especieId)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS personal (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nombre TEXT NOT NULL,
                        cargo TEXT NOT NULL,
                        especialidad TEXT NOT NULL,
                        contacto TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS actividades (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        areaId INTEGER NOT NULL,
                        personalId INTEGER NOT NULL,
                        fechaInicio TEXT NOT NULL,
                        fechaFin TEXT NOT NULL,
                        descripcion TEXT NOT NULL,
                        FOREIGN KEY(areaId)
                            REFERENCES areas(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT,
                        FOREIGN KEY(personalId)
                            REFERENCES personal(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_actividades_areaId ON actividades(areaId)"
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_actividades_personalId ON actividades(personalId)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE areas ADD COLUMN fechaCreacion TEXT NOT NULL DEFAULT ''"
                )

                db.execSQL(
                    "ALTER TABLE personal ADD COLUMN telefono TEXT NOT NULL DEFAULT ''"
                )

                db.execSQL(
                    "ALTER TABLE personal ADD COLUMN correo TEXT NOT NULL DEFAULT ''"
                )

                db.execSQL(
                    "UPDATE personal SET correo = contacto WHERE contacto LIKE '%@%'"
                )

                db.execSQL(
                    "UPDATE personal SET telefono = contacto WHERE contacto NOT LIKE '%@%'"
                )

                db.execSQL(
                    "ALTER TABLE personal DROP COLUMN contacto"
                )

                db.execSQL(
                    "ALTER TABLE actividades ADD COLUMN nombre TEXT NOT NULL DEFAULT ''"
                )
            }
        }
    }
}