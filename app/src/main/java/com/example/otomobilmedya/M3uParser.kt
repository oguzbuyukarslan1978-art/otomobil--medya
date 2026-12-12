package com.example.otomobilmedya

import android.content.Context

data class RadioStation(
    val id: String,
    val title: String,
    val group: String,
    val url: String
)

data class RadioPlaylist(
    val id: String,
    val title: String,
    val stations: List<RadioStation>
)

object M3uParser {

    private const val PLAYLISTS_DIR = "playlists"
    private val GROUP_REGEX = Regex("group-title=\"([^\"]+)\"")

    fun loadPlaylistsFromAssets(context: Context): List<RadioPlaylist> {
        val assetManager = context.assets
        val files = assetManager.list(PLAYLISTS_DIR)
            ?.filter { it.endsWith(".m3u", ignoreCase = true) || it.endsWith(".m3u8", ignoreCase = true) }
            ?.sorted()
            ?: emptyList()

        val playlists = mutableListOf<RadioPlaylist>()
        var globalIndex = 1

        for (fileName in files) {
            val content = assetManager.open("$PLAYLISTS_DIR/$fileName")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            val stations = parseM3u(content, fileName, startIndex = globalIndex)
            globalIndex += stations.size

            if (stations.isNotEmpty()) {
                val playlistTitle = stations.firstOrNull { it.group.isNotBlank() }?.group
                    ?: formatFileName(fileName)
                playlists.add(
                    RadioPlaylist(
                        id = "playlist_${fileName.substringBeforeLast('.')}",
                        title = playlistTitle,
                        stations = stations
                    )
                )
            }
        }
        return playlists
    }

    fun parseM3u(content: String, sourceName: String = "custom", startIndex: Int = 1): List<RadioStation> {
        val stations = mutableListOf<RadioStation>()
        var pendingTitle: String? = null
        var pendingGroup = ""
        var index = startIndex

        for (rawLine in content.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            if (line.startsWith("#EXTINF", ignoreCase = true)) {
                pendingGroup = GROUP_REGEX.find(line)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                val commaIdx = line.lastIndexOf(',')
                pendingTitle = if (commaIdx != -1 && commaIdx + 1 < line.length) {
                    line.substring(commaIdx + 1).trim()
                } else {
                    null
                }
            } else if (line.startsWith("#")) {
                continue
            } else if (line.startsWith("http://", ignoreCase = true) || line.startsWith("https://", ignoreCase = true)) {
                val title = pendingTitle?.takeIf { it.isNotBlank() } ?: "Radyo $index"
                val group = pendingGroup.ifBlank { formatFileName(sourceName) }
                stations.add(
                    RadioStation(
                        id = "radio_${index++}",
                        title = title,
                        group = group,
                        url = line
                    )
                )
                pendingTitle = null
                pendingGroup = ""
            }
        }
        return stations
    }

    private fun formatFileName(fileName: String): String {
        return fileName.substringBeforeLast('.')
            .replace(Regex("^\\d+_"), "")
            .replace('_', ' ')
            .replace('-', ' ')
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
            .ifBlank { "Radyo Listesi" }
    }
}
