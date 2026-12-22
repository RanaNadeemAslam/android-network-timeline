package dev.nadeemaslam.handoff

/** Android's default network, with no addresses, SSIDs, or traffic inspection. */
data class Link(val transports: String, val validated: Boolean)
data class Entry(val elapsedMs: Long, val message: String)

/** Call on a single thread with monotonically increasing timestamps. */
class Timeline(private val start: Long) {
    private var current: Long? = null
    private var link: Link? = null
    private var pendingSince: Long? = null
    private var sequence = 0

    private fun entry(now: Long, text: String) = Entry(now - start, text)

    fun available(id: Long, now: Long): Entry? {
        if (current == id) return null
        val previous = link?.transports
        current = id
        sequence++
        link = null
        pendingSince = pendingSince ?: now
        val prefix = if (previous == null) "" else "Replacing $previous. "
        return entry(now, "${prefix}Default #$sequence selected")
    }

    fun update(id: Long, value: Link, now: Long): Entry? {
        if (id != current || link == value) return null
        link = value
        val state = if (value.validated) {
            val delay = pendingSince?.let { " after ${now - it} ms" }.orEmpty()
            pendingSince = null
            "validated$delay"
        } else {
            pendingSince = pendingSince ?: now
            "awaiting validation"
        }
        return entry(now, "#$sequence ${value.transports} · $state")
    }

    fun lost(id: Long, now: Long): Entry? {
        if (current != id) return null
        current = null
        link = null
        pendingSince = pendingSince ?: now
        return entry(now, "Default #$sequence lost")
    }
}
