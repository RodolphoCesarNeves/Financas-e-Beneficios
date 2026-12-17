package br.com.rodolpho.financasebeneficios.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit
import kotlin.math.pow

class EconomicIndicatorsWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val selic = fetchLatest("https://api.bcb.gov.br/dados/serie/bcdata.sgs.432/dados/ultimos/1?formato=json").lastOrNull()
                ?: error("A série Selic não retornou dados.")
            val ipcaValues = fetchLatest("https://api.bcb.gov.br/dados/serie/bcdata.sgs.433/dados/ultimos/12?formato=json")
            require(ipcaValues.isNotEmpty()) { "A série do IPCA não retornou dados." }
            val ipca12m = EconomicIndicatorCalculator.ipcaAccumulated12Months(ipcaValues.map { it.second })
            val cdiDaily = fetchLatest("https://api.bcb.gov.br/dados/serie/bcdata.sgs.12/dados/ultimos/1?formato=json").lastOrNull()
                ?: error("A série CDI não retornou dados.")
            val cdiAnnual = ((1.0 + cdiDaily.second / 100.0).pow(252.0) - 1.0) * 100.0
            val preferences = applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            preferences.edit()
                .putString("selic_value", selic.second.toString())
                .putString("selic_date", selic.first)
                .putString("ipca_12m_value", ipca12m.toString())
                .putString("ipca_date", ipcaValues.last().first)
                .putString("cdi_annual_value", cdiAnnual.toString())
                .putString("cdi_date", cdiDaily.first)
                .putLong("last_successful_update", System.currentTimeMillis())
                .apply()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun fetchLatest(endpoint: String): List<Pair<String, Double>> {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "FinancasEBeneficios-Android")
        }
        try {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONArray(response)
            return (0 until json.length()).map { index ->
                val item = json.getJSONObject(index)
                item.getString("data") to item.getString("valor").replace(",", ".").toDouble()
            }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val PREFERENCES = "finance_indicators"
        private const val PERIODIC_NAME = "economic-indicators-daily-refresh"

        fun schedule(context: Context) {
            val manager = WorkManager.getInstance(context)
            manager.enqueueUniqueWork(
                "economic-indicators-initial-refresh",
                androidx.work.ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<EconomicIndicatorsWorker>().build()
            )
            manager.enqueueUniquePeriodicWork(
                PERIODIC_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<EconomicIndicatorsWorker>(24, TimeUnit.HOURS).build()
            )
        }
    }
}
