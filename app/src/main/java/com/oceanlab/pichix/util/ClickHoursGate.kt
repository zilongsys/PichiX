package com.oceanlab.pichix.util

import android.content.Context
import com.oceanlab.pichix.data.AppSettings
import com.oceanlab.pichix.data.OfferLogger
import com.oceanlab.pichix.data.OfferLogEntry
import com.oceanlab.pichix.data.OfferStatus

/**
 * Caché del horario automático. El grabber solo lee [shouldWait] / [idleDelayMs];
 * el CSV se lee al recalcular (arranque, Config, tomas nuevas).
 */
object ClickHoursGate {

    @Volatile private var plan: ClickHoursPlanner.Plan? = null
    @Volatile private var settingsKey: String = ""
    @Volatile private var computedAt: Long = 0L
    @Volatile private var recomputePosted: Boolean = false
    @Volatile var waiting: Boolean = false
        private set

    fun invalidate() {
        plan = null
        computedAt = 0L
        settingsKey = ""
    }

    fun recompute(context: Context): ClickHoursPlanner.Plan {
        val app = context.applicationContext
        val settings = AppSettings(app)
        val key = settingsKeyOf(settings)
        val now = System.currentTimeMillis()
        if (!isActive(settings)) {
            val disabled = ClickHoursPlanner.Plan(
                alwaysClick = true,
                windowsByWeekday = List(7) { emptyList() },
                acceptCount = 0,
                reason = "off",
            )
            plan = disabled
            settingsKey = key
            computedAt = now
            waiting = false
            return disabled
        }
        val computed = computeFromLogs(app, settings, now)
        plan = computed
        settingsKey = key
        computedAt = now
        return computed
    }

    /** Algún modo de horario activo (Smart manda sobre «horas buenas»). */
    fun isActive(settings: AppSettings): Boolean =
        settings.smartClickEnabled || settings.clickGoodHoursEnabled

    /** Plan según el historial, aunque el interruptor esté apagado (vista previa). */
    fun computeFromLogs(
        context: Context,
        settings: AppSettings = AppSettings(context.applicationContext),
        nowMs: Long = System.currentTimeMillis(),
    ): ClickHoursPlanner.Plan {
        val app = context.applicationContext
        val since = nowMs - ClickHoursPlanner.LOOKBACK_MS
        val entries = try {
            OfferLogger(app).getEntriesSince(since)
        } catch (_: Exception) {
            emptyList()
        }
        if (settings.smartClickEnabled) {
            return ClickHoursPlanner.computeSmart(
                offerAtMs = smartAppearances(entries),
                nowMs = nowMs,
                params = ClickHoursPlanner.SmartParams(
                    slotMin = settings.smartSlotMin,
                    ofBestPct = settings.smartPct,
                    minOffers = settings.smartMinOffers,
                ),
            )
        }
        val accepts = entries.filter { it.status == OfferStatus.ACCEPTED }.map { it.timestamp }
        return ClickHoursPlanner.compute(
            acceptAtMs = accepts,
            nowMs = nowMs,
            params = ClickHoursPlanner.Params(
                marginMin = settings.clickGoodHoursMarginMin,
                ofBestPct = settings.clickGoodHoursPct,
                minAccepts = settings.clickGoodHoursMinAccepts,
            ),
        )
    }

    /** Ofertas distintas vistas (VISTA, ACEPTADA, RECHAZADA, PERDIDA) con el momento en que aparecieron. */
    fun smartAppearances(entries: List<OfferLogEntry>): List<Long> =
        ClickHoursPlanner.distinctAppearances(
            entries.asSequence()
                .filter {
                    it.status == OfferStatus.SEEN || it.status == OfferStatus.ACCEPTED ||
                        it.status == OfferStatus.REJECTED || it.status == OfferStatus.MISS
                }
                .map { e ->
                    val at = if (e.firstSeenAt > 0L) e.firstSeenAt else e.timestamp
                    val key = "${"%.2f".format(java.util.Locale.US, e.price)}|${e.station}|${e.timeWindow}|${e.blockDateIso.ifBlank { e.blockDate }}"
                    ClickHoursPlanner.Sighting(key, at)
                }
                .toList(),
        )

    fun scheduleReport(context: Context, nowMs: Long = System.currentTimeMillis()): String {
        val settings = AppSettings(context.applicationContext)
        val plan = computeFromLogs(context, settings, nowMs)
        val lines = mutableListOf<String>()
        val smart = settings.smartClickEnabled
        lines += if (smart) "Modo Smart (tramos de ${settings.smartSlotMin} min)" else "Clic solo en horas buenas"
        if (!isActive(settings)) {
            lines += "Interruptor apagado: ahora clica a cualquier hora."
            lines += "Así quedarían las franjas si lo activas:"
        }
        lines += ""
        if (plan.alwaysClick) {
            if (smart) {
                lines += "Pocas ofertas vistas en 30 días (${plan.acceptCount} de ${settings.smartMinOffers} mín.)."
            } else {
                lines += "Pocas tomas ACEPTADA en 30 días (${plan.acceptCount} de ${settings.clickGoodHoursMinAccepts} mín.)."
            }
            lines += "El bot clica a cualquier hora hasta reunir más historial."
            return lines.joinToString("\n").trim()
        }
        val state = when {
            !isActive(settings) -> "vista previa (aún no recorta clics)"
            plan.contains(nowMs) -> "ahora clicando"
            else -> plan.nextStartLabel(nowMs)?.let { "esperando $it" } ?: "fuera de franja"
        }
        lines += "Estado: $state"
        lines += if (smart) "Ofertas distintas (30 días): ${plan.acceptCount}" else "Tomas ACEPTADA (30 días): ${plan.acceptCount}"
        if (smart) {
            val (wd, _) = ClickHoursPlanner.weekdayAndMinute(nowMs)
            val mins = ClickHoursPlanner.minutesPerDay(plan.windowsByWeekday.getOrNull(wd).orEmpty())
            lines += "Hoy clica ${mins / 60} h ${mins % 60} min de 24 h"
        }
        lines += ""
        lines += plan.weekScheduleText(nowMs)
        if (smart) {
            lines += ""
            lines += "Solo aprende de lo que el bot ve: si nunca clica a una hora, no sabrá si allí salen ofertas."
        }
        return lines.joinToString("\n")
    }

    fun currentPlan(): ClickHoursPlanner.Plan? = plan

    fun shouldWait(context: Context, nowMs: Long = System.currentTimeMillis()): Boolean {
        val settings = AppSettings(context)
        if (!isActive(settings)) {
            waiting = false
            return false
        }
        val cached = plan
        if (cached == null || settingsKey != settingsKeyOf(settings) ||
            nowMs - computedAt > staleMs(settings)
        ) {
            requestRecomputeAsync(context)
            waiting = false
            return false
        }
        if (cached.alwaysClick) {
            waiting = false
            return false
        }
        val wait = !cached.contains(nowMs)
        waiting = wait
        return wait
    }

    fun idleDelayMs(context: Context, nowMs: Long = System.currentTimeMillis()): Long {
        if (!shouldWait(context, nowMs)) return 0L
        val wait = plan?.millisUntilOpen(nowMs) ?: 0L
        return ClickHoursPlanner.idleDelayMs(wait)
    }

    fun statusText(nowMs: Long = System.currentTimeMillis()): String {
        val cached = plan ?: return ""
        return when (cached.reason) {
            "off" -> ""
            "few_data" ->
                if (cached.smart) "Smart: aún pocas ofertas vistas en 30 días (${cached.acceptCount}); se clica siempre."
                else "Aún no hay suficientes tomas ACEPTADA en 30 días (${cached.acceptCount}); se clica siempre."
            else -> {
                val today = cached.todayLabel(nowMs)
                val next = cached.nextStartLabel(nowMs)
                val prefix = if (cached.smart) "Smart · " else ""
                prefix + when {
                    cached.contains(nowMs) -> "$today · en franja"
                    next != null -> "$today · esperando $next"
                    else -> today
                }
            }
        }
    }

    fun waitLabel(nowMs: Long = System.currentTimeMillis()): String? {
        val cached = plan ?: return null
        if (cached.alwaysClick || cached.contains(nowMs)) return null
        return cached.nextStartLabel(nowMs)
    }

    fun needsRefresh(settings: AppSettings, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!isActive(settings)) return plan?.reason != "off"
        if (plan == null) return true
        if (settingsKey != settingsKeyOf(settings)) return true
        return nowMs - computedAt > staleMs(settings)
    }

    private fun requestRecomputeAsync(context: Context) {
        if (recomputePosted) return
        recomputePosted = true
        val app = context.applicationContext
        Thread {
            try {
                recompute(app)
            } catch (_: Exception) {
            } finally {
                recomputePosted = false
            }
        }.start()
    }

    /** Smart se recalcula cada hora (aprende de cada oferta vista); el modo por tomas, cada 12 h. */
    private fun staleMs(settings: AppSettings): Long =
        if (settings.smartClickEnabled) SMART_STALE_MS else ClickHoursPlanner.STALE_MS

    private const val SMART_STALE_MS = 60L * 60 * 1000

    private fun settingsKeyOf(settings: AppSettings): String =
        "${settings.clickGoodHoursEnabled}|${settings.clickGoodHoursMarginMin}|${settings.clickGoodHoursPct}|${settings.clickGoodHoursMinAccepts}" +
            "|${settings.smartClickEnabled}|${settings.smartSlotMin}|${settings.smartPct}|${settings.smartMinOffers}"
}
