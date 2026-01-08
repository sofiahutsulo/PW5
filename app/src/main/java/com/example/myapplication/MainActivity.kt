package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val edOmegaOc = findViewById<EditText>(R.id.edOmegaOc)
        val edTBocHours = findViewById<EditText>(R.id.edTBocHours)
        val edKpMaxHours = findViewById<EditText>(R.id.edKpMaxHours)
        val edOmegaSv = findViewById<EditText>(R.id.edOmegaSv)

        val btnFillReliability = findViewById<Button>(R.id.btnFillReliability)
        val btnCalcReliability = findViewById<Button>(R.id.btnCalcReliability)
        val tvReliabilityResult = findViewById<TextView>(R.id.tvReliabilityResult)

        val edOmega = findViewById<EditText>(R.id.edOmega)
        val edTBYears = findViewById<EditText>(R.id.edTBYears)
        val edKp = findViewById<EditText>(R.id.edKp)
        val edPm = findViewById<EditText>(R.id.edPm)
        val edTm = findViewById<EditText>(R.id.edTm)
        val edZa = findViewById<EditText>(R.id.edZa)
        val edZp = findViewById<EditText>(R.id.edZp)

        val btnFillLosses = findViewById<Button>(R.id.btnFillLosses)
        val btnCalcLosses = findViewById<Button>(R.id.btnCalcLosses)
        val tvLossesResult = findViewById<TextView>(R.id.tvLossesResult)

        val btnClearAll = findViewById<Button>(R.id.btnClearAll)

        btnFillReliability.setOnClickListener {

            edOmegaOc.setText("0.295")
            edTBocHours.setText("10.7")
            edKpMaxHours.setText("43")
            edOmegaSv.setText("0.02")
            tvReliabilityResult.text = "Заповнив контрольними даними. Натисни «Розрахувати»."
        }

        btnFillLosses.setOnClickListener {

            edOmega.setText("0.01")
            edTBYears.setText("0.045")
            edKp.setText("0.004")
            edPm.setText("5120")
            edTm.setText("6451")
            edZa.setText("23.6")
            edZp.setText("17.6")
            tvLossesResult.text = "Заповнив контрольними даними. Натисни «Розрахувати»."
        }

        btnCalcReliability.setOnClickListener {
            val omegaOc = readDouble(edOmegaOc)
            val tBocHours = readDouble(edTBocHours)
            val kpMaxHours = readDouble(edKpMaxHours)
            val omegaSv = readDouble(edOmegaSv)

            if (omegaOc == null || tBocHours == null || kpMaxHours == null || omegaSv == null) {
                tvReliabilityResult.text = "Помилка: заповни всі поля числами."
                return@setOnClickListener
            }
            if (omegaOc <= 0 || tBocHours <= 0 || kpMaxHours <= 0 || omegaSv < 0) {
                tvReliabilityResult.text = "Помилка: перевір значення (ω>0, t>0, kп,max>0, ω_св≥0)."
                return@setOnClickListener
            }

            // формули (як в методичці):
            // kа,oc = ω_oc * tв,oc / 8760
            val kaOc = omegaOc * (tBocHours / 8760.0)


            val kpOc = 1.2 * (kpMaxHours / 8760.0)

            val omegaDk = 2.0 * omegaOc * (kaOc + kpOc)


            // ω_дс = ω_дк + ω_св
            val omegaDs = omegaDk + omegaSv

            val better = when {
                omegaDs < omegaOc -> "Висновок: двоколова система надійніша (менша частота відмов)."
                abs(omegaDs - omegaOc) < 1e-9 -> "Висновок: приблизно однакова надійність."
                else -> "Висновок: за введеними даними одноколова виглядає надійнішою (перевір введення)."
            }

            tvReliabilityResult.text = buildString {
                append("Результати (Приклад 3.1 / введені дані):\n\n")
                append("Одноколова:\n")
                append("ω_oc = ${fmt(omegaOc)} 1/рік\n")
                append("tв,oc = ${fmt(tBocHours)} год\n")
                append("kа,oc = ${fmt(kaOc)}\n")
                append("kп,oc = ${fmt(kpOc)}\n\n")
                append("Двоколова:\n")
                append("ω_дк = ${fmt(omegaDk)} 1/рік\n")
                append("ω_дс = ${fmt(omegaDs)} 1/рік\n\n")
                append(better)
            }
        }

        btnCalcLosses.setOnClickListener {
            val omega = readDouble(edOmega)
            val tBYears = readDouble(edTBYears)
            val kp = readDouble(edKp)
            val pm = readDouble(edPm)
            val tm = readDouble(edTm)
            val za = readDouble(edZa)
            val zp = readDouble(edZp)

            if (omega == null || tBYears == null || kp == null || pm == null || tm == null || za == null || zp == null) {
                tvLossesResult.text = "Помилка: заповни всі поля числами."
                return@setOnClickListener
            }
            if (omega <= 0 || tBYears <= 0 || kp < 0 || pm <= 0 || tm <= 0 || za < 0 || zp < 0) {
                tvLossesResult.text = "Помилка: перевір значення (ω>0, tв>0, kп≥0, Pм>0, Tм>0)."
                return@setOnClickListener
            }

            // kа = ω * tв (tв у роках)
            val ka = omega * tBYears

            // M(Wнед,а) = kа * Pм * Tм
            val mwA = ka * pm * tm

            // M(Wнед,п) = kп * Pм * Tм
            val mwP = kp * pm * tm

            // M(Зпер) = Zа*M(Wнед,а) + Zп*M(Wнед,п)
            val mz = za * mwA + zp * mwP

            tvLossesResult.text = buildString {
                append("Результати (Приклад 3.2 / введені дані):\n\n")
                append("kа = ω·tв = ${fmt(ka)}\n")
                append("M(Wнед,а) = ${fmt(mwA)} кВт·год\n")
                append("M(Wнед,п) = ${fmt(mwP)} кВт·год\n")
                append("M(Зпер) = ${fmtMoney(mz)} грн\n")
            }
        }

        btnClearAll.setOnClickListener {
            listOf(
                edOmegaOc, edTBocHours, edKpMaxHours, edOmegaSv,
                edOmega, edTBYears, edKp, edPm, edTm, edZa, edZp
            ).forEach { it.setText("") }

            tvReliabilityResult.text = "Результат..."
            tvLossesResult.text = "Результат..."
        }
    }

    private fun readDouble(ed: EditText): Double? {
        val s = ed.text?.toString()?.trim().orEmpty()
        if (s.isEmpty()) return null
        val normalized = s.replace(',', '.')
        return normalized.toDoubleOrNull()
    }

    private fun fmt(x: Double): String {
        return String.format(Locale.US, "%.6g", x)
    }

    private fun fmtMoney(x: Double): String {
        return String.format(Locale.US, "%.0f", x)
    }
}
