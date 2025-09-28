package task1

import java.util.Locale
import kotlin.math.abs

data class FuelInput(
    val H: Double, val C: Double, val S: Double,
    val N: Double, val O: Double, val W: Double, val A: Double
)

data class FuelResults(
    val kRS: Double, val kRG: Double,
    val dry: Map<String, Double>,         // H,C,S,N,O,A
    val combust: Map<String, Double>,     // H,C,S,N,O
    val Qr_MJ: Double,                    // робоча маса
    val Qs_MJ: Double,                    // суха маса
    val Qg_MJ: Double                     // горюча маса
)

fun calcFuel(i: FuelInput): FuelResults {
    val kRS = 100.0 / (100.0 - i.W)
    val kRG = 100.0 / (100.0 - i.W - i.A)

    val dry = mapOf(
        "H" to i.H * kRS,
        "C" to i.C * kRS,
        "S" to i.S * kRS,
        "N" to i.N * kRS,
        "O" to i.O * kRS,
        "A" to i.A * kRS
    )

    val combust = mapOf(
        "H" to i.H * kRG,
        "C" to i.C * kRG,
        "S" to i.S * kRG,
        "N" to i.N * kRG,
        "O" to i.O * kRG
    )

    val Qr_kJ = 339.0 * i.C + 1030.0 * i.H - 108.8 * (i.O - i.S) - 25.0 * i.W
    val Qr_MJ = Qr_kJ / 1000.0

    // Перерахунок теплоти за табл. 1.2
    val Qs_MJ = (Qr_MJ + 0.025 * i.W) * 100.0 / (100.0 - i.W)
    val Qg_MJ = (Qr_MJ + 0.025 * i.W) * 100.0 / (100.0 - i.W - i.A)

    return FuelResults(kRS, kRG, dry, combust, Qr_MJ, Qs_MJ, Qg_MJ)
}

private fun Double.f(n: Int = 2) = "%.${n}f".format(Locale.US, this)
private fun Map<String, Double>.sum() = this.values.sum()

private fun almostEq(a: Double, b: Double, eps: Double = 1e-2) = abs(a - b) <= eps

private fun header(t: String) {
    println("\n================== $t ==================")
}

private fun printRun(title: String, input: FuelInput) {
    header(title)

    println("Вихідні (робоча маса, %): H=${input.H}  C=${input.C}  S=${input.S}  N=${input.N}  O=${input.O}  W=${input.W}  A=${input.A}")
    val sumR = input.H + input.C + input.S + input.N + input.O + input.W + input.A
    println("Сума (робоча) = ${sumR.f(2)} %")

    val r = calcFuel(input)

    println("\nКоефіцієнти:")
    println("K_RS = ${r.kRS.f(4)};  K_RG = ${r.kRG.f(4)}")

    println("\nСуха маса (%):")
    println("H=${r.dry["H"]!!.f()}  C=${r.dry["C"]!!.f()}  S=${r.dry["S"]!!.f()}  N=${r.dry["N"]!!.f()}  O=${r.dry["O"]!!.f()}  A=${r.dry["A"]!!.f()}")
    println("Перевірка суми (суха) = ${r.dry.sum().f(2)} %")

    println("\nГорюча маса (%):")
    println("H=${r.combust["H"]!!.f()}  C=${r.combust["C"]!!.f()}  S=${r.combust["S"]!!.f()}  N=${r.combust["N"]!!.f()}  O=${r.combust["O"]!!.f()}")
    println("Перевірка суми (горюча) = ${r.combust.sum().f(2)} %")

    println("\nНижча теплота згоряння (МДж/кг):")
    println("Q_H^R = ${r.Qr_MJ.f(4)}  (робоча)")
    println("Q_H^S = ${r.Qs_MJ.f(4)}  (суха)")
    println("Q_H^G = ${r.Qg_MJ.f(4)}  (горюча)")
}

private fun checkControlExample() {
    // Дані з розділу 1.2.1: HP=1.9; CP=21.1; SP=2.60; NP=0.20; OP=7.10; WP=53.0; AP=14.1
    val ctrl = FuelInput(H=1.9, C=21.1, S=2.6, N=0.2, O=7.1, W=53.0, A=14.1)
    val r = calcFuel(ctrl)

    // Очікувані значення
    val exp_kRS = 2.13
    val exp_kRG = 3.04
    val exp_dry = mapOf("H" to 4.04, "C" to 44.94, "S" to 5.54, "N" to 0.426, "O" to 15.12, "A" to 30.00)
    val exp_comb = mapOf("H" to 5.78, "C" to 64.14, "S" to 7.90, "N" to 0.608, "O" to 21.58)
    val exp_Qr = 7.2953
    val exp_Qs = 18.34
    val exp_Qg = 26.20

    header("Контрольний приклад")

    fun ok(b: Boolean) = if (b) "OK" else "NOT OK"

    println("K_RS=${r.kRS.f(4)} (очікув. $exp_kRS)  → ${ok(almostEq(r.kRS, exp_kRS, 0.01))}")
    println("K_RG=${r.kRG.f(4)} (очікув. $exp_kRG)  → ${ok(almostEq(r.kRG, exp_kRG, 0.01))}")

    println("\nСуха маса (%):")
    for ((k, v) in exp_dry) {
        val got = r.dry[k]!!
        println("$k=${got.f()} (очікув. ${v.f()})  → ${ok(almostEq(got, v, 0.02))}")
    }
    println("Сума (суха)=${r.dry.sum().f(2)} %")

    println("\nГорюча маса (%):")
    for ((k, v) in exp_comb) {
        val got = r.combust[k]!!
        println("$k=${got.f()} (очікув. ${v.f()})  → ${ok(almostEq(got, v, 0.02))}")
    }
    println("Сума (горюча)=${r.combust.sum().f(2)} %")

    println("\nНижча теплота (МДж/кг):")
    println("Q_H^R=${r.Qr_MJ.f(4)} (очікув. ${exp_Qr.f(4)}) → ${ok(almostEq(r.Qr_MJ, exp_Qr, 1e-3))}")
    println("Q_H^S=${r.Qs_MJ.f(2)} (очікув. ${exp_Qs.f(2)}) → ${ok(almostEq(r.Qs_MJ, exp_Qs, 0.05))}")
    println("Q_H^G=${r.Qg_MJ.f(2)} (очікув. ${exp_Qg.f(2)}) → ${ok(almostEq(r.Qg_MJ, exp_Qg, 0.05))}")
}

fun main() {
    Locale.setDefault(Locale.US)

    // 1) Варіант 3 з таблиці
    val variant3 = FuelInput(H = 3.8, C = 62.4, S = 3.6, N = 1.1, O = 4.3, W = 6.0, A = 18.8)
    printRun("Варіант 3", variant3)

    // 2) Контрольний приклад + автоперевірка відповідності
    checkControlExample()
}
