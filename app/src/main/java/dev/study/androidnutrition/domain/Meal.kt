package dev.study.androidnutrition.domain

data class Meal(val name: String, val energy: Double) {
    init { require(name.isNotBlank() && energy.isFinite() && energy > 0.0) }
}
fun Iterable<Meal>.totalEnergy() = sumOf { it.energy }
