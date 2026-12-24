package com.toufikhasan.bmf.art

import com.toufikhasan.bmf.model.Book
import com.toufikhasan.bmf.model.BookPalette

private const val WHITE = 0xFFFFFFL
private const val BLOSSOM = 0xF28F79L

object BookArt {
    private const val COVER_WIDTH = 200.0
    private const val COVER_HEIGHT = 300.0
    private const val HERO_WIDTH = 390.0
    private const val HERO_HEIGHT = 300.0

    private val covers = mutableMapOf<String, Artwork>()
    private val heroes = mutableMapOf<String, Artwork>()

    fun cover(book: Book): Artwork = covers.getOrPut(book.id) {
        val scene = sceneOf(book)
        artwork(COVER_WIDTH, COVER_HEIGHT) { scene.cover(this, book.palette) }
    }

    fun hero(book: Book): Artwork = heroes.getOrPut(book.id) {
        val scene = sceneOf(book)
        artwork(HERO_WIDTH, HERO_HEIGHT) { scene.hero(this, book.palette) }
    }

    private fun sceneOf(book: Book): Scene = when (book.id) {
        "treasure_island" -> Sea
        "alice_in_wonderland" -> RabbitHole
        "kabuliwala" -> Mountains
        "sherlock_holmes" -> Skyline
        "jungle_book" -> Jungle
        "little_women" -> Sisters
        "pride_and_prejudice" -> Faces
        "secret_garden" -> GardenDoor
        else -> error("No artwork for ${book.id}")
    }
}

private interface Scene {
    fun cover(art: ArtBuilder, colors: BookPalette)
    fun hero(art: ArtBuilder, colors: BookPalette)
}

private object Sea : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = with(art) {
        circle(colors.accent, 140.0, 150.0, 42.0)
        path(colors.deep, "M0 215 Q50 190 100 215 Q150 240 200 215 L200 300 L0 300 Z")
        path(colors.base, "M0 245 Q50 225 100 245 Q150 265 200 245 L200 300 L0 300 Z")
        path(colors.accent, "M52 205 L122 205 L108 229 L66 229 Z")
        path(WHITE, "M86 200 L86 140 L120 192 Z")
    }

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        circle(colors.accent, 312.0, 86.0, 58.0)
        path(WHITE, "M222 160 L222 62 L280 148 Z")
        path(colors.deep, "M0 178 Q98 138 195 174 Q292 210 390 174 L390 300 L0 300 Z")
        path(colors.accent, "M160 160 L284 160 L259 202 L185 202 Z")
    }
}

private object RabbitHole : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = hole(art, colors)

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M0 250 Q195 205 390 250 L390 300 L0 300 Z")
        place(1.15, 170.0, -112.0) { hole(this, colors) }
    }

    private fun hole(art: ArtBuilder, colors: BookPalette) = with(art) {
        circle(colors.deep, 100.0, 215.0, 78.0)
        circle(colors.base, 100.0, 215.0, 54.0)
        circle(colors.deep, 100.0, 215.0, 38.0)
        ellipse(colors.accent, 87.0, 180.0, 9.0, 34.0)
        ellipse(colors.accent, 113.0, 180.0, 9.0, 34.0)
        circle(colors.accent, 100.0, 222.0, 25.0)
        circle(colors.deep, 91.0, 219.0, 3.0)
        circle(colors.deep, 109.0, 219.0, 3.0)
    }
}

private object Mountains : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M0 240 L60 165 L105 220 L150 150 L200 215 L200 300 L0 300 Z")
        circle(colors.accent, 58.0, 140.0, 22.0)
        traveller(this, colors)
    }

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M0 230 L90 140 L170 215 L270 90 L390 205 L390 300 L0 300 Z")
        circle(colors.accent, 346.0, 74.0, 30.0)
        place(1.0, 170.0, -78.0) { traveller(this, colors) }
    }

    private fun traveller(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.accent, "M78 300 L78 245 Q100 200 122 245 L122 300 Z")
        circle(colors.base, 100.0, 208.0, 14.0)
        path(colors.accent, "M83 204 Q100 172 117 204 Z")
    }
}

private object Skyline : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M0 300 L0 190 L34 190 L34 168 L64 168 L64 208 L100 208 L100 152 L134 152 L134 196 L164 196 L164 172 L200 172 L200 300 Z")
        lens(this, colors)
    }

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M0 300 L0 176 L54 176 L54 146 L104 146 L104 190 L158 190 L158 122 L214 122 L214 168 L262 168 L262 96 L318 96 L318 150 L390 150 L390 300 Z")
        place(1.0, 170.0, -100.0) { lens(this, colors) }
    }

    private fun lens(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.accent, "M125 234 L160 272", 16.0)
        circle(colors.accent, 96.0, 205.0, 38.0, 12.0)
    }
}

private object Jungle : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = with(art) {
        circle(colors.accent, 100.0, 190.0, 52.0)
        path(colors.deep, "M0 300 Q10 170 92 150 Q70 230 60 300 Z")
        path(colors.deep, "M200 300 Q190 170 118 160 Q136 230 142 300 Z")
        path(colors.deep, "M52 300 Q100 240 148 300 Z")
    }

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        circle(colors.accent, 270.0, 120.0, 70.0)
        path(colors.deep, "M150 300 Q160 130 262 92 Q236 200 226 300 Z")
        path(colors.deep, "M390 300 Q390 120 290 104 Q318 200 322 300 Z")
        path(colors.deep, "M0 300 Q0 190 70 160 Q62 230 76 300 Z")
        path(colors.deep, "M0 236 Q195 180 390 236 L390 300 L0 300 Z")
    }
}

private object Sisters : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = sisters(art, colors)

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M0 224 Q195 176 390 224 L390 300 L0 300 Z")
        place(1.0, 170.0, -92.0) { sisters(this, colors) }
    }

    private fun sisters(art: ArtBuilder, colors: BookPalette) = with(art) {
        val heads = listOf(182.0, 168.0, 190.0, 202.0)
        heads.forEachIndexed { index, y ->
            val x = 40.0 + index * 40
            val dress = if (index % 2 == 0) colors.accent else WHITE
            circle(dress, x, y, 13.0)
            path(
                dress,
                "M${x - 20} 300 Q${x - 18} ${y + 23} $x ${y + 15} Q${x + 18} ${y + 23} ${x + 20} 300 Z",
            )
        }
    }
}

private object Faces : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = faces(art, colors)

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        place(1.15, 148.0, -105.0) { faces(this, colors) }
        path(colors.deep, "M0 236 Q195 200 390 236 L390 300 L0 300 Z")
    }

    private fun faces(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.accent, "M0 300 Q0 262 36 252 Q22 200 40 176 Q58 156 78 170 Q82 184 80 194 L92 212 L82 218 Q86 236 70 240 Q70 254 92 300 Z")
        path(colors.deep, "M200 300 Q200 262 164 252 Q178 200 160 176 Q142 156 122 170 Q118 184 120 194 L108 212 L118 218 Q114 236 130 240 Q130 254 108 300 Z")
        path(colors.deep, "M28 186 Q36 136 86 166 Q58 168 52 206 Q34 210 28 186 Z")
        path(colors.accent, "M172 186 Q164 140 116 164 Q144 170 148 206 Q166 210 172 186 Z")
    }
}

private object GardenDoor : Scene {
    override fun cover(art: ArtBuilder, colors: BookPalette) = door(art, colors)

    override fun hero(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M0 214 Q195 170 390 214 L390 300 L0 300 Z")
        place(1.0, 172.0, -84.0) { door(this, colors) }
    }

    private fun door(art: ArtBuilder, colors: BookPalette) = with(art) {
        path(colors.deep, "M30 300 L30 205 Q100 110 170 205 L170 300 Z")
        path(colors.accent, "M50 300 L50 215 Q100 148 150 215 L150 300 Z")
        circle(colors.deep, 132.0, 250.0, 6.0)
        listOf(26.0 to 210.0, 44.0 to 178.0, 74.0 to 154.0, 126.0 to 154.0, 156.0 to 178.0, 174.0 to 210.0)
            .forEach { (x, y) ->
                circle(BLOSSOM, x, y, 13.0)
                circle(colors.accent, x, y, 5.0)
            }
    }
}
