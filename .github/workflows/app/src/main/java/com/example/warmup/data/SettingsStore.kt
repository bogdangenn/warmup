package com.example.warmup.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("warmup")

class SettingsStore(private val ctx: Context) {
    private object K {
        val THREADS = intPreferencesKey("threads")
        val TEMP = intPreferencesKey("temp")
        val EFFECT = stringPreferencesKey("effect")
        val CP = longPreferencesKey("cp")
        val CA = longPreferencesKey("ca")
        val CBG = longPreferencesKey("cbg")
        val CSL = longPreferencesKey("csl")
        val CSH = longPreferencesKey("csh")
        val CD = longPreferencesKey("cd")
    }

    val threads = ctx.ds.data.map { it[K.THREADS] ?: (Runtime.getRuntime().availableProcessors() - 1).coerceAtLeast(1) }
    val tempLimit = ctx.ds.data.map { it[K.TEMP] ?: 55 }
    val effect = ctx.ds.data.map { it[K.EFFECT] ?: "fire" }
    val colorPrimary = ctx.ds.data.map { it[K.CP] ?: 0xFF00B4FF }
    val colorAccent = ctx.ds.data.map { it[K.CA] ?: 0xFFFF6B00 }
    val colorBg = ctx.ds.data.map { it[K.CBG] ?: 0xFF0E0E14 }
    val sliderLow = ctx.ds.data.map { it[K.CSL] ?: 0xFF2196F3 }
    val sliderHigh = ctx.ds.data.map { it[K.CSH] ?: 0xFFF44336 }
    val colorDanger = ctx.ds.data.map { it[K.CD] ?: 0xFFFF1744 }

    suspend fun setThreads(v: Int) = ctx.ds.edit { it[K.THREADS] = v }
    suspend fun setTempLimit(v: Int) = ctx.ds.edit { it[K.TEMP] = v }
    suspend fun setEffect(v: String) = ctx.ds.edit { it[K.EFFECT] = v }
    suspend fun setPrimary(c: Long) = ctx.ds.edit { it[K.CP] = c }
    suspend fun setAccent(c: Long) = ctx.ds.edit { it[K.CA] = c }
    suspend fun setBg(c: Long) = ctx.ds.edit { it[K.CBG] = c }
    suspend fun setSliderLow(c: Long) = ctx.ds.edit { it[K.CSL] = c }
    suspend fun setSliderHigh(c: Long) = ctx.ds.edit { it[K.CSH] = c }
    suspend fun setDanger(c: Long) = ctx.ds.edit { it[K.CD] = c }
}
