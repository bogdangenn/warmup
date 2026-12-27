package com.example.warmup.service

import android.app.*
import android.content.*
import android.os.*
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

data class ThermalState(
    val maxCpuTemp: Float = -1f,
    val batteryTemp: Float = -1f,
    val batteryPercent: Int = -1,
    val cpuLoad: Float = 0f
)

class StressService : Service() {

    companion object {
        const val ACTION_START = "start"
        const val ACTION_STOP = "stop"
        const val EXTRA_THREADS = "t"
        const val EXTRA_TEMP = "temp"
        private const val CH = "warmup"
        val isRunning = MutableStateFlow(false)
        val thermal = MutableStateFlow(ThermalState())
    }

    private val running = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val jobs = mutableListOf<Job>()
    private var wake: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        val ch = NotificationChannel(CH, "WarmUp", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val n = intent.getIntExtra(EXTRA_THREADS, 4)
                val limit = intent.getFloatExtra(EXTRA_TEMP, 55f)
                startForeground(1, notif("Разгон: $n потоков"))
                wake = (getSystemService(POWER_SERVICE) as PowerManager)
                    .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "warmup:cpu")
                    .apply { acquire(60 * 60 * 1000L) }
                startStress(n, limit)
            }
            ACTION_STOP -> stopAll()
        }
        return START_NOT_STICKY
    }

    private fun startStress(n: Int, limit: Float) {
        if (!running.compareAndSet(false, true)) return
        isRunning.value = true

        repeat(n) { id ->
            jobs += scope.launch {
                var x = id * 0x9E3779B9L + 1
                while (running.get()) {
                    repeat(1_000_000) {
                        x = x * 6364136223846793005L + 1442695040888963407L
                        x = x xor (x ushr 33)
                    }
                    yield()
                }
            }
        }

        jobs += scope.launch(Dispatchers.IO) {
            val arr = IntArray(16 * 1024 * 1024)
            var v = 1
            while (running.get()) {
                for (i in arr.indices step 64) { arr[i] = v; v = v * 31 + 7 }
                delay(20)
            }
        }

        jobs += scope.launch(Dispatchers.IO) {
            val f = File(cacheDir, "stress.bin")
            val chunk = ByteArray(8 * 1024 * 1024) { it.toByte() }
            while (running.get()) {
                f.outputStream().use { it.write(chunk) }
                f.inputStream().use { it.read(chunk) }
                delay(20)
            }
            f.delete()
        }

        jobs += scope.launch(Dispatchers.IO) {
            var prevTotal = 0L; var prevIdle = 0L
            while (running.get()) {
                val st = readThermal(prevTotal, prevIdle)
                prevTotal = st.second; prevIdle = st.third
                thermal.value = st.first
                val maxT = maxOf(st.first.maxCpuTemp, st.first.batteryTemp)
                if (maxT > 0 && maxT >= limit) {
                    stopAll(); break
                }
                delay(1000)
            }
        }
    }

    private fun readThermal(pTotal: Long, pIdle: Long): Triple<ThermalState, Long, Long> {
        var maxCpu = -1f
        File("/sys/class/thermal").listFiles()?.forEach { d ->
            if (!d.name.startsWith("thermal_zone")) return@forEach
            try {
                val raw = File(d, "temp").readText().trim().toFloat()
                val c = if (raw > 1000) raw / 1000f else raw
                if (c in 1f..150f && c > maxCpu) maxCpu = c
            } catch (_: Exception) {}
        }

        var batt = -1f
        val batIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        batIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)?.let {
            if (it != Int.MIN_VALUE) batt = it / 10f
        }

        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

        var load = 0f
        var total = pTotal; var idle = pIdle
        try {
            val line = File("/proc/stat").readLines().first { it.startsWith("cpu ") }
            val p = line.split(" ").filter { it.isNotBlank() }.drop(1).map { it.toLong() }
            val i = p[3] + p[4]
            val t = p.sum()
            val dT = t - pTotal; val dI = i - pIdle
            total = t; idle = i
            if (dT > 0) load = (1f - dI.toFloat() / dT) * 100f
        } catch (_: Exception) {}

        return Triple(ThermalState(maxCpu, batt, pct, load), total, idle)
    }

    private fun stopAll() {
        running.set(false)
        jobs.forEach { it.cancel() }; jobs.clear()
        wake?.release()
        isRunning.value = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun notif(text: String) = NotificationCompat.Builder(this, CH)
        .setContentTitle("WarmUp").setContentText(text)
        .setSmallIcon(android.R.drawable.ic_dialog_info).setOngoing(true).build()

    override fun onBind(i: Intent?) = null
    override fun onDestroy() { stopAll(); super.onDestroy() }
}
