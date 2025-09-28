package task2

import java.util.Locale

data class MazutInput(
    val Cg: Double,   // %, горюча маса
    val Hg: Double,   // %
    val Og: Double,   // %
    val Sg: Double,   // %
    val Qdaf: Double, // МДж/кг (нижча теплота для горючої маси)
    val Wr: Double,   // %, вологість робочої маси
    val Ad: Double,   // %, зольність сухої маси
    val Vg: Double    // мг/кг, ванадій у горючій масі
)

data class MazutResult(
    val Cr: Double, val Hr: Double, val Or: Double, val Sr: Double, // % (робоча маса)
    val Ar: Double,  // % (робоча маса)
    val Vr: Double,  // мг/кг (робоча маса)
    val Qr: Double   // МДж/кг (нижча теплота для робочої маси)
)

fun calcMazutToWorking(i: MazutInput): MazutResult {
    // Ar = Ad * (100 - Wr) / 100
    val Ar = i.Ad * (100.0 - i.Wr) / 100.0

    // factor = (100 - Wr - Ar) / 100  — множник переходу з горючої в робочу масу для елементів і Qi
    val factor = (100.0 - i.Wr - Ar) / 100.0

    val Cr = i.Cg * factor
    val Hr = i.Hg * factor
    val Or = i.Og * factor
    val Sr = i.Sg * factor

    // V_r = V_g * (100 - W_r) / 100
    val Vr = i.Vg * (100.0 - i.Wr) / 100.0

    // Q_r = Q_daf * factor - 0.025 * W_r   (МДж/кг)
    val Qr = i.Qdaf * factor - 0.025 * i.Wr

    return MazutResult(Cr, Hr, Or, Sr, Ar, Vr, Qr)
}

private fun Double.f(n: Int = 2) = "%.${n}f".format(Locale.US, this)

private fun readDouble(prompt: String, default: Double? = null): Double {
    while (true) {
        print("$prompt" + if (default != null) " [${default}]: " else ": ")
        val line = readLine()?.trim().orEmpty()
        if (line.isEmpty() && default != null) return default
        try { return line.replace(',', '.').toDouble() }
        catch (_: Exception) { println("  → Введи число (можна з десятковою крапкою).") }
    }
}

private fun runOnce(input: MazutInput) {
    println("\nВихідні дані (горюча маса):")
    println("C_g=${input.Cg}%  H_g=${input.Hg}%  O_g=${input.Og}%  S_g=${input.Sg}%")
    println("Q_daf=${input.Qdaf} МДж/кг  W_r=${input.Wr}%  A_d=${input.Ad}%  V_g=${input.Vg} мг/кг")

    val r = calcMazutToWorking(input)

    println("\nРезультат для РОБОЧОЇ маси:")
    println("C_r=${r.Cr.f()}%  H_r=${r.Hr.f()}%  O_r=${r.Or.f()}%  S_r=${r.Sr.f()}%")
    println("A_r=${r.Ar.f()}%  V_r=${r.Vr.f()} мг/кг")
    println("Q_r=${r.Qr.f(2)} МДж/кг")

    val sum = r.Cr + r.Hr + r.Or + r.Sr + r.Ar
    println("Перевірка суми компонентів (без N): ${sum.f(2)} %\n")
}

fun main() {
    Locale.setDefault(Locale.US)

    // Контрольний приклад із методички
    val control = MazutInput(
        Cg = 85.50, Hg = 11.20, Og = 0.80, Sg = 2.50,
        Qdaf = 40.40, Wr = 2.00, Ad = 0.15, Vg = 333.3
    )

    while (true) {
        println("Мазут: перерахунок на робочу масу")
        println("1) Контрольний приклад")
        println("2) Ввести свої значення")
        println("3) Вихід")
        print("Обери пункт (1-3): ")
        when (readLine()?.trim()) {
            "1" -> runOnce(control)
            "2" -> {
                println("\nВведи параметри (Enter — значення з прикладу):")
                val Cg   = readDouble("C_g, %", control.Cg)
                val Hg   = readDouble("H_g, %", control.Hg)
                val Og   = readDouble("O_g, %", control.Og)
                val Sg   = readDouble("S_g, %", control.Sg)
                val Qdaf = readDouble("Q_daf, МДж/кг", control.Qdaf)
                val Wr   = readDouble("W_r, % (вологість робочої маси)", control.Wr)
                val Ad   = readDouble("A_d, % (зольність сухої маси)", control.Ad)
                val Vg   = readDouble("V_g, мг/кг", control.Vg)
                runOnce(MazutInput(Cg, Hg, Og, Sg, Qdaf, Wr, Ad, Vg))
            }
            "3" -> { println("Готово."); return }
            else -> println("Невірний вибір, спробуй ще раз.\n")
        }
    }
}
