package tw.asm.livewallpaper

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.net.TrafficStats
import java.io.File
import java.util.Locale

data class SystemSnapshot(
    val model: String,
    val android: String,
    val kernel: String,
    val cpuName: String,
    val cpuCores: Int,
    val cpuFreqs: List<String>,
    val ramTotal: Long,
    val ramAvailable: Long,
    val storageTotal: Long,
    val storageFree: Long,
    val batteryPercent: Int,
    val batteryTempC: Float?,
    val batteryVoltage: Float?,
    val batteryCurrentMa: Int?,
    val rxBytes: Long,
    val txBytes: Long,
    val uptimeSeconds: Long,
    val gpu: String,
    val thermalStatus: String
) {
    companion object {
        fun read(context: Context): SystemSnapshot {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
            val stat = StatFs(Environment.getDataDirectory().path)
            val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val temp = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            val voltage = battery?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val current = if (Build.VERSION.SDK_INT >= 21)
                bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) else Int.MIN_VALUE

            val cpuCount = Runtime.getRuntime().availableProcessors()
            val freqs = (0 until cpuCount).map { i ->
                val f = File("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")
                val khz = runCatching { f.readText().trim().toLong() }.getOrNull()
                if (khz == null) "CPU$i  N/A" else "CPU$i  ${"%.2f".format(Locale.US, khz / 1_000_000.0)} GHz"
            }
            val cpuName = runCatching {
                File("/proc/cpuinfo").readLines().firstOrNull { it.startsWith("Hardware") || it.startsWith("model name") }
                    ?.substringAfter(':')?.trim()
            }.getOrNull() ?: Build.HARDWARE

            val gpuName = runCatching {
                val props = listOf("/sys/class/kgsl/kgsl-3d0/gpu_model", "/sys/class/misc/mali0/device/gpuinfo")
                props.firstNotNullOfOrNull { p -> File(p).takeIf { it.canRead() }?.readText()?.trim() }
            }.getOrNull() ?: "Vendor GPU (usage unavailable)"

            val thermal = if (Build.VERSION.SDK_INT >= 29) {
                val pm = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
                when (pm.currentThermalStatus) {
                    0 -> "NONE"; 1 -> "LIGHT"; 2 -> "MODERATE"; 3 -> "SEVERE"
                    4 -> "CRITICAL"; 5 -> "EMERGENCY"; 6 -> "SHUTDOWN"; else -> "N/A"
                }
            } else "N/A"

            return SystemSnapshot(
                model = "${Build.MANUFACTURER} ${Build.MODEL}",
                android = "Android ${Build.VERSION.RELEASE} / API ${Build.VERSION.SDK_INT}",
                kernel = System.getProperty("os.version") ?: "N/A",
                cpuName = cpuName,
                cpuCores = cpuCount,
                cpuFreqs = freqs,
                ramTotal = mem.totalMem,
                ramAvailable = mem.availMem,
                storageTotal = stat.totalBytes,
                storageFree = stat.availableBytes,
                batteryPercent = if (level >= 0 && scale > 0) level * 100 / scale else -1,
                batteryTempC = if (temp >= 0) temp / 10f else null,
                batteryVoltage = if (voltage >= 0) voltage / 1000f else null,
                batteryCurrentMa = if (current != Int.MIN_VALUE) current / 1000 else null,
                rxBytes = TrafficStats.getTotalRxBytes(),
                txBytes = TrafficStats.getTotalTxBytes(),
                uptimeSeconds = android.os.SystemClock.elapsedRealtime() / 1000,
                gpu = gpuName,
                thermalStatus = thermal
            )
        }
    }
}
