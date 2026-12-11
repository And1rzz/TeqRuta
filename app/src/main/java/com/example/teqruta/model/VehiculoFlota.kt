package com.example.teqruta.model

import kotlin.math.roundToInt

/**
 * Jerarquía POO de flota vehicular de TEQMED SpA (IE 1.3.1 — Clases, Herencia y Polimorfismo).
 *
 * Define el comportamiento base para calcular combustible y exige a cada subclase
 * implementar su política específica de desgaste y reembolso mediante polimorfismo.
 */
abstract class VehiculoFlota(
    open val id: Long,
    open val nombre: String,
    open val rendimientoKmLitro: Double
) {
    abstract val tipo: String

    open fun calcularCostoCombustible(kmDeclarados: Int, tarifaPorLitro: Int): Int {
        if (kmDeclarados <= 0 || rendimientoKmLitro <= 0.0 || tarifaPorLitro <= 0) return 0
        return ((kmDeclarados.toDouble() / rendimientoKmLitro) * tarifaPorLitro).roundToInt()
    }

    /** Método polimórfico: cada tipo de vehículo aplica su propia regla de bonificación por desgaste. */
    abstract fun calcularBonificacionDesgaste(kmDeclarados: Int): Int

    /** Costo operativo total estimado (combustible + peaje + bonificación polimórfica). */
    open fun calcularCostoOperativoTotal(kmDeclarados: Int, tarifaPorLitro: Int, peaje: Int): Int {
        val peajeSeguro = peaje.coerceAtLeast(0)
        return calcularCostoCombustible(kmDeclarados, tarifaPorLitro) +
            calcularBonificacionDesgaste(kmDeclarados) +
            peajeSeguro
    }

    abstract fun descripcionPolitica(): String
}

/** Vehículo propiedad de TEQMED SpA: la empresa cubre mantención, no aplica bono de desgaste. */
class VehiculoEmpresa(
    id: Long,
    nombre: String,
    rendimientoKmLitro: Double
) : VehiculoFlota(id, nombre, rendimientoKmLitro) {

    override val tipo: String = "Empresa"

    override fun calcularBonificacionDesgaste(kmDeclarados: Int): Int = 0

    override fun descripcionPolitica(): String =
        "Flota empresa TEQMED: rinde combustible + peaje (mantención cubierta por empresa)."
}

/** Vehículo particular del técnico: incluye bonificación por desgaste vehicular por kilómetro. */
class VehiculoParticular(
    id: Long,
    nombre: String,
    rendimientoKmLitro: Double,
    val bonoDesgastePorKm: Int = BONO_DESGASTE_DEFAULT_KM
) : VehiculoFlota(id, nombre, rendimientoKmLitro) {

    override val tipo: String = "Particular"

    override fun calcularBonificacionDesgaste(kmDeclarados: Int): Int {
        if (kmDeclarados <= 0 || bonoDesgastePorKm <= 0) return 0
        return kmDeclarados * bonoDesgastePorKm
    }

    override fun descripcionPolitica(): String =
        "Vehículo particular: combustible + peaje + bono desgaste ref. \$${bonoDesgastePorKm}/km."

    companion object {
        const val BONO_DESGASTE_DEFAULT_KM = 45
    }
}

/** Convierte un modelo plano de persistencia Room a su instancia polimórfica de dominio. */
fun Vehiculo.aVehiculoFlota(): VehiculoFlota {
    return if (tipo.equals("Particular", ignoreCase = true)) {
        VehiculoParticular(id = id, nombre = nombre, rendimientoKmLitro = rendimientoKmLitro)
    } else {
        VehiculoEmpresa(id = id, nombre = nombre, rendimientoKmLitro = rendimientoKmLitro)
    }
}
