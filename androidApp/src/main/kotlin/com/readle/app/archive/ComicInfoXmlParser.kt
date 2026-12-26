package com.readle.app.archive

import org.w3c.dom.Document
import org.xml.sax.InputSource
import java.io.StringReader

/**
 * Parser for ComicRack ComicInfo.xml metadata.
 */
class ComicInfoXmlParser {

    /**
     * Parses ComicInfo.xml and extracts metadata fields.
     * Supported tags: Title, Series, Number, StoryArc, Characters, Publisher,
     * Year, Volume, Genre, Summary, Description, Writer, Editor, Ink artist,
     * Colorist, Letterer, Cover artist, Tags, Web.
     */
    fun parse(xmlText: String): Map<String, String> {
        val result = mutableMapOf<String, String>()

        try {
            val documentBuilder = javax.xml.parsers.DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
            val document: Document = documentBuilder.parse(InputSource(StringReader(xmlText)))
            document.documentElement.normalize()

            val tagMappings = mapOf(
                "Title" to "title",
                "Series" to "series",
                "Number" to "issue",
                "StoryArc" to "arc",
                "Publisher" to "publisher",
                "Year" to "year",
                "Volume" to "volume",
                "Genre" to "genre",
                "Summary" to "synopsis",
                "Description" to "synopsis",
                "Writer" to "writer",
                "Editor" to "editor",
                "Ink Artist" to "inkArtist",
                "Colorist" to "colorist",
                "Letterer" to "letterer",
                "Cover Artist" to "coverArtist",
                "Tags" to "tags",
                "Web" to "web",
            )

            for ((xmlTag, domainField) in tagMappings) {
                val elements = document.getElementsByTagName(xmlTag)
                if (elements.length > 0) {
                    result[domainField] = elements.item(0).textContent
                }
            }

            // Characters are stored as "Name (Role), Name (Role)" format
            val charactersElement = document.getElementsByTagName("Characters").item(0)
            if (charactersElement != null) {
                result["characters"] = charactersElement.textContent
            }

            // Read direction: Manga = RTL
            val formatElement = document.getElementsByTagName("Format").item(0)
            if (formatElement != null) {
                val format = formatElement.textContent.lowercase()
                result["cf_kind"] = when {
                    "manga" in format -> "manga"
                    "manhwa" in format -> "manhwa"
                    "manhua" in format -> "manhua"
                    "webtoon" in format -> "webtoon"
                    else -> "comic"
                }
                result["cf_direction"] = if (format.contains("manga") || format.contains("manhwa")) "true" else "false"
            }

        } catch (e: Exception) {
            // If parsing fails, return empty map
            result.clear()
        }

        return result
    }
}
