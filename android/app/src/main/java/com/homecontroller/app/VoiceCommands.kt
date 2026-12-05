package com.homecontroller.app

/** Parses the extras delivered by Assistant App Actions / static shortcuts. */
object VoiceCommands {

    data class Command(
        val channels: List<Int> = emptyList(),
        val on: Boolean = true,
        val fanSpeed: Int? = null
    )

    private val NUMBER_WORDS = mapOf(
        "1" to 1, "one" to 1,
        "2" to 2, "two" to 2,
        "3" to 3, "three" to 3,
        "4" to 4, "four" to 4,
        "5" to 5, "five" to 5,
        "6" to 6, "six" to 6,
        "7" to 7, "seven" to 7
    )

    fun parse(action: String?, device: String?, speed: String?): List<Command> {
        val result = mutableListOf<Command>()

        val deviceName = device?.trim()?.lowercase().orEmpty()
        if (deviceName.isNotEmpty()) {
            parsePower(action)?.let { on ->
                channelsFor(deviceName).takeIf { it.isNotEmpty() }
                    ?.let { result.add(Command(channels = it, on = on)) }
            }
        }

        parseSpeed(speed)?.let { result.add(Command(fanSpeed = it)) }
        return result
    }

    private fun parsePower(action: String?): Boolean? {
        val a = action?.trim()?.lowercase() ?: return null
        return when {
            a.contains("off") -> false
            a.contains("on") -> true
            else -> null
        }
    }

    private fun channelsFor(device: String): List<Int> = when {
        device.contains("all light") -> (1..7).toList()
        device.contains("fan") -> listOf(Protocol.RELAY_CH_FAN)
        device.contains("light") -> lightChannel(device)?.let { listOf(it) } ?: emptyList()
        else -> emptyList()
    }

    private fun lightChannel(device: String): Int? {
        val tokens = device.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        val lightIndex = tokens.indexOfFirst { it == "light" || it == "lights" }
        val afterLight = if (lightIndex >= 0) tokens.drop(lightIndex + 1) else emptyList()
        for (token in afterLight + tokens) {
            NUMBER_WORDS[token]?.let { if (it in 1..7) return it }
        }
        return null
    }

    private fun parseSpeed(speed: String?): Int? {
        val s = speed?.trim()?.lowercase() ?: return null
        if (s.contains("boost") || s.contains("max")) return Protocol.FAN_LEVEL_BOOST
        val numeric = Regex("\\d+").find(s)?.value?.toIntOrNull()
            ?: s.split(Regex("[^a-z0-9]+")).firstNotNullOfOrNull { NUMBER_WORDS[it] }
        return numeric?.takeIf { it in 1..Protocol.FAN_LEVELS }
    }
}
