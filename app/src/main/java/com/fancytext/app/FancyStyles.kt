package com.fancytext.app

data class FancyStyle(
    val id: String,
    val name: String,
    val preview: String,
    val transform: (String) -> String
)

private fun codePoint(cp: Int): String = String(Character.toChars(cp))

private fun intRange(start: Int): IntArray = IntArray(26) { start + it }

private fun mapOfCodePoints(
    upper: IntArray,
    lower: IntArray,
    digits: IntArray? = null
): Map<Char, String> {
    val result = mutableMapOf<Char, String>()
    upper.forEachIndexed { index, cp -> result['A' + index] = codePoint(cp) }
    lower.forEachIndexed { index, cp -> result['a' + index] = codePoint(cp) }
    digits?.forEachIndexed { index, cp -> result['0' + index] = codePoint(cp) }
    return result
}

private fun sequenceMap(
    upperStart: Int,
    lowerStart: Int,
    digits: IntArray? = null,
    lowerUsesUpper: Boolean = false
): Map<Char, String> {
    val result = mutableMapOf<Char, String>()
    for (i in 0..25) {
        result['A' + i] = codePoint(upperStart + i)
        result['a' + i] = codePoint((if (lowerUsesUpper) upperStart else lowerStart) + i)
    }
    digits?.forEachIndexed { index, cp -> result['0' + index] = codePoint(cp) }
    return result
}

private fun mapOfStrings(
    upper: String? = null,
    lower: String? = null,
    digits: String? = null,
    punctuation: Map<Char, String> = emptyMap()
): Map<Char, String> {
    val result = mutableMapOf<Char, String>()
    upper?.forEachIndexed { index, c -> result['A' + index] = c.toString() }
    lower?.forEachIndexed { index, c -> result['a' + index] = c.toString() }
    digits?.forEachIndexed { index, c -> result['0' + index] = c.toString() }
    result.putAll(punctuation)
    return result
}

private fun replaceMapped(input: String, map: Map<Char, String>): String = buildString {
    input.forEach { ch -> append(map[ch] ?: ch.toString()) }
}

private fun combine(input: String, mark: Char): String = buildString {
    var index = 0
    while (index < input.length) {
        val cp = Character.codePointAt(input, index)
        val width = Character.charCount(cp)
        appendCodePoint(cp)
        if (!Character.isWhitespace(cp)) append(mark)
        index += width
    }
}

private fun reverseCodePoints(value: String): String {
    val points = mutableListOf<Int>()
    var index = 0
    while (index < value.length) {
        val cp = Character.codePointAt(value, index)
        points.add(cp)
        index += Character.charCount(cp)
    }
    return buildString {
        for (i in points.indices.reversed()) appendCodePoint(points[i])
    }
}

private val boldMap = mapOfCodePoints(
    intArrayOf(0x1D400, 0x1D401, 0x1D402, 0x1D403, 0x1D404, 0x1D405, 0x1D406, 0x1D407,
        0x1D408, 0x1D409, 0x1D40A, 0x1D40B, 0x1D40C, 0x1D40D, 0x1D40E, 0x1D40F,
        0x1D410, 0x1D411, 0x1D412, 0x1D413, 0x1D414, 0x1D415, 0x1D416, 0x1D417,
        0x1D418, 0x1D419),
    intArrayOf(0x1D41A, 0x1D41B, 0x1D41C, 0x1D41D, 0x1D41E, 0x1D41F, 0x1D420, 0x1D421,
        0x1D422, 0x1D423, 0x1D424, 0x1D425, 0x1D426, 0x1D427, 0x1D428, 0x1D429,
        0x1D42A, 0x1D42B, 0x1D42C, 0x1D42D, 0x1D42E, 0x1D42F, 0x1D430, 0x1D431,
        0x1D432, 0x1D433),
    intArrayOf(0x1D7CE, 0x1D7CF, 0x1D7D0, 0x1D7D1, 0x1D7D2, 0x1D7D3, 0x1D7D4, 0x1D7D5, 0x1D7D6, 0x1D7D7)
)

private val italicMap = mapOfCodePoints(
    intRange(0x1D434),
    intRange(0x1D44E)
).toMutableMap().apply { put('h', "\u210E") }.toMap()

private val boldItalicMap = mapOfCodePoints(
    intRange(0x1D468),
    intRange(0x1D482)
)

private val scriptMap = mapOfCodePoints(
    intArrayOf(0x1D49C, 0x212C, 0x1D49E, 0x1D49F, 0x2130, 0x2131, 0x1D4A2, 0x210B,
        0x2110, 0x1D4A5, 0x1D4A6, 0x2112, 0x2133, 0x1D4A9, 0x1D4AA, 0x1D4AB,
        0x1D4AC, 0x211B, 0x1D4AE, 0x1D4AF, 0x1D4B0, 0x1D4B1, 0x1D4B2, 0x1D4B3,
        0x1D4B4, 0x1D4B5),
    intArrayOf(0x1D4B6, 0x1D4B7, 0x1D4B8, 0x1D4B9, 0x212F, 0x1D4BB, 0x210A, 0x1D4BD,
        0x1D4BE, 0x1D4BF, 0x1D4C0, 0x1D4C1, 0x1D4C2, 0x1D4C3, 0x2134, 0x1D4C5,
        0x1D4C6, 0x1D4C7, 0x1D4C8, 0x1D4C9, 0x1D4CA, 0x1D4CB, 0x1D4CC, 0x1D4CD,
        0x1D4CE, 0x1D4CF)
)

private val boldScriptMap = mapOfCodePoints(
    intRange(0x1D4D0),
    intRange(0x1D4EA)
)

private val frakturMap = mapOfCodePoints(
    intArrayOf(0x1D504, 0x1D505, 0x212D, 0x1D507, 0x1D508, 0x1D509, 0x1D50A, 0x210C,
        0x2111, 0x1D50D, 0x1D50E, 0x1D50F, 0x1D510, 0x1D511, 0x1D512, 0x1D513,
        0x1D514, 0x211C, 0x1D516, 0x1D517, 0x1D518, 0x1D519, 0x1D51A, 0x1D51B,
        0x1D51C, 0x2128),
    intRange(0x1D51E)
)

private val boldFrakturMap = mapOfCodePoints(
    intRange(0x1D56C),
    intRange(0x1D586)
)

private val doubleStruckMap = mapOfCodePoints(
    intArrayOf(0x1D538, 0x1D539, 0x2102, 0x1D53B, 0x1D53C, 0x1D53D, 0x1D53E, 0x210D,
        0x1D540, 0x1D541, 0x1D542, 0x1D543, 0x1D544, 0x2115, 0x1D546, 0x2119,
        0x211A, 0x211D, 0x1D54A, 0x1D54B, 0x1D54C, 0x1D54D, 0x1D54E, 0x1D54F,
        0x1D550, 0x2124),
    intRange(0x1D552),
    intArrayOf(0x1D7D8, 0x1D7D9, 0x1D7DA, 0x1D7DB, 0x1D7DC, 0x1D7DD, 0x1D7DE, 0x1D7DF, 0x1D7E0, 0x1D7E1)
)

private val sansBoldMap = mapOfCodePoints(
    intRange(0x1D5A0),
    intRange(0x1D5BA),
    intArrayOf(0x1D7E2, 0x1D7E3, 0x1D7E4, 0x1D7E5, 0x1D7E6, 0x1D7E7, 0x1D7E8, 0x1D7E9, 0x1D7EA, 0x1D7EB)
)

private val sansItalicMap = mapOfCodePoints(
    intRange(0x1D5D4),
    intRange(0x1D5EE)
)

private val sansBoldItalicMap = mapOfCodePoints(
    intRange(0x1D608),
    intRange(0x1D622)
)

private val monospaceMap = mapOfCodePoints(
    intRange(0x1D670),
    intRange(0x1D68A),
    intArrayOf(0x1D7F6, 0x1D7F7, 0x1D7F8, 0x1D7F9, 0x1D7FA, 0x1D7FB, 0x1D7FC, 0x1D7FD, 0x1D7FE, 0x1D7FF)
)

private val circledMap = sequenceMap(
    0x24B6,
    0x24D0,
    intArrayOf(0x24EA, 0x2460, 0x2461, 0x2462, 0x2463, 0x2464, 0x2465, 0x2466, 0x2467, 0x2468)
)

private val darkCircleMap = sequenceMap(
    0x1F150,
    0x1F150,
    intArrayOf(0x24EA, 0x2776, 0x2777, 0x2778, 0x2779, 0x277A, 0x277B, 0x277C, 0x277D, 0x277E),
    lowerUsesUpper = true
)

private val squaredMap = sequenceMap(
    0x1F170,
    0x1F170,
    intArrayOf(0x1F100, 0x1F101, 0x1F102, 0x1F103, 0x1F104, 0x1F105, 0x1F106, 0x1F107, 0x1F108, 0x1F109),
    lowerUsesUpper = true
)

private val upsideDownPunctuation = mapOf(
    '.' to "Ë™", ',' to "'", '?' to "Â¿", '!' to "Â¡", '"' to "â€ž", '\'' to "'",
    '(' to ")", ')' to "(", '[' to "]", ']' to "[", '{' to "}", '}' to "{",
    '<' to ">", '>' to "<", '&' to "â…‹", '_' to "â€¾"
)

private val upsideDownMap = mapOfStrings(
    upper = "âˆ€á—ºÆ†pÆŽâ„²â…HIÅ¿â‹ŠË¥WNOÔ€ÎŒá´šSâŠ¥âˆ©Î›MXâ…„Z",
    lower = "ÉqÉ”pÇÉŸÆƒÉ¥á´‰É¾ÊžlÉ¯uodbÉ¹sÊ‡nÊŒÊxÊŽz",
    digits = "0Æ–á„…Æã„£Ï›9ã„¥86",
    punctuation = upsideDownPunctuation
)

private val mirrorPunctuation = mapOf(
    '(' to ")", ')' to "(", '[' to "]", ']' to "[", '{' to "}", '}' to "{",
    '<' to ">", '>' to "<", '.' to "Ë™", ',' to "'", '?' to "Â¿", '!' to "Â¡",
    '"' to "â€ž", '\'' to "'", '&' to "â…‹", '_' to "â€¾"
)

private val mirroredMap = mapOfStrings(
    upper = "âˆ€á—ºÆ†pÆŽâ„²â…HÅ¿IÊžË¥WNOÔ€ÎŒá´šSâŠ¥âˆ©MXÎ›â…„Z",
    lower = "É’pÉ”qÉ˜êŸ»á´™É¥á´‰É¾ÊžlÉ¯uodbÉ¹sÊ‡nÊŒÊxÊŽz",
    digits = "0Æ–á„…Æã„£Ï›9ã„¥86",
    punctuation = mirrorPunctuation
)

private val smallCapsMap = mapOfStrings(
    lower = "áµƒáµ‡á¶œáµˆáµ‰á¶ áµÊ°â±Ê²áµË¡áµâ¿áµ’áµ–áµ Ê³Ë¢áµ—áµ˜áµ›Ê·Ë£Ê¸á¶»"
)

private val superscriptMap = mapOfStrings(
    lower = "áµƒáµ‡á¶œáµˆáµ‰á¶ áµÊ°â±Ê²áµË¡áµâ¿áµ’áµ–áµ Ê³Ë¢áµ—áµ˜áµ›Ê·Ë£Ê¸á¶»",
    digits = "â°Â¹Â²Â³â´âµâ¶â·â¸â¹"
)

private val subscriptMap = mapOfStrings(
    lower = "â‚áµ¦cdâ‚‘fgâ‚•áµ¢â±¼â‚–â‚—â‚˜â‚™â‚’â‚šqáµ£â‚›â‚œáµ¤áµ¥wâ‚“yz",
    digits = "â‚€â‚â‚‚â‚ƒâ‚„â‚…â‚†â‚‡â‚ˆâ‚‰"
)

private val fullwidthMap: Map<Char, String> = buildMap {
    put(' ', "\u3000")
    for (code in 33..126) put(code.toChar(), codePoint(code + 0xFEE0))
}

private fun bold(input: String): String = replaceMapped(input, boldMap)
private fun italic(input: String): String = replaceMapped(input, italicMap)
private fun boldItalic(input: String): String = replaceMapped(input, boldItalicMap)
private fun script(input: String): String = replaceMapped(input, scriptMap)
private fun boldScript(input: String): String = replaceMapped(input, boldScriptMap)
private fun fraktur(input: String): String = replaceMapped(input, frakturMap)
private fun boldFraktur(input: String): String = replaceMapped(input, boldFrakturMap)
private fun doubleStruck(input: String): String = replaceMapped(input, doubleStruckMap)
private fun sansBold(input: String): String = replaceMapped(input, sansBoldMap)
private fun sansItalic(input: String): String = replaceMapped(input, sansItalicMap)
private fun sansBoldItalic(input: String): String = replaceMapped(input, sansBoldItalicMap)
private fun monospace(input: String): String = replaceMapped(input, monospaceMap)
private fun circled(input: String): String = replaceMapped(input, circledMap)
private fun darkCircle(input: String): String = replaceMapped(input, darkCircleMap)
private fun squared(input: String): String = replaceMapped(input, squaredMap)
private fun strikethrough(input: String): String = combine(input, '\u0336')
private fun underline(input: String): String = combine(input, '\u0332')
private fun doubleUnderline(input: String): String = combine(input, '\u0333')
private fun overline(input: String): String = combine(input, '\u0305')
private fun wavy(input: String): String = combine(input, '\u033C')
private fun upsideDown(input: String): String = reverseCodePoints(replaceMapped(input, upsideDownMap))
private fun mirrored(input: String): String = reverseCodePoints(replaceMapped(input, mirroredMap))
private fun smallCaps(input: String): String = replaceMapped(input, smallCapsMap)
private fun fullwidth(input: String): String = replaceMapped(input, fullwidthMap)
private fun superscript(input: String): String = replaceMapped(input, superscriptMap)
private fun subscript(input: String): String = replaceMapped(input, subscriptMap)
private fun tiny(input: String): String = replaceMapped(input.lowercase(), smallCapsMap)
private fun bracketed(input: String): String = "âŸ¦ $input âŸ§"
private fun spaced(input: String): String = buildString {
    var index = 0
    var first = true
    while (index < input.length) {
        if (!first) append('\u2009')
        val cp = Character.codePointAt(input, index)
        appendCodePoint(cp)
        index += Character.charCount(cp)
        first = false
    }
}

private fun keycap(input: String): String = buildString {
    input.forEach { ch ->
        if (ch in '0'..'9') {
            append(ch)
            append('\uFE0F')
            append('\u20E3')
        } else {
            append(ch)
        }
    }
}

private fun boxed(input: String): String = combine(input, '\u20DE')
private fun diamond(input: String): String = combine(input, '\u20DF')

object FancyStyles {
    val all: List<FancyStyle> = listOf(
        style("bold", "Bold", ::bold),
        style("italic", "Italic", ::italic),
        style("bold-italic", "Bold Italic", ::boldItalic),
        style("script", "Script", ::script),
        style("bold-script", "Bold Script", ::boldScript),
        style("fraktur", "Gothic", ::fraktur),
        style("bold-fraktur", "Bold Gothic", ::boldFraktur),
        style("double-struck", "Double Struck", ::doubleStruck),
        style("sans-bold", "Sans Bold", ::sansBold),
        style("sans-italic", "Sans Italic", ::sansItalic),
        style("sans-bold-italic", "Sans Bold Italic", ::sansBoldItalic),
        style("monospace", "Monospace", ::monospace),
        style("circled", "Bubble", ::circled),
        style("dark-circle", "Dark Bubble", ::darkCircle),
        style("squared", "Square", ::squared),
        style("strikethrough", "Strikethrough", ::strikethrough),
        style("underline", "Underline", ::underline),
        style("double-underline", "Double Underline", ::doubleUnderline),
        style("overline", "Overline", ::overline),
        style("wavy", "Wavy", ::wavy),
        style("upside-down", "Upside Down", ::upsideDown),
        style("small-caps", "Small Caps", ::smallCaps),
        style("fullwidth", "Wide", ::fullwidth),
        style("mirrored", "Mirrored", ::mirrored),
        style("bracketed", "Bracketed", ::bracketed),
        style("spaced", "Spaced Out", ::spaced),
        style("keycap", "Keycap", ::keycap),
        style("boxed", "Boxed", ::boxed),
        style("diamond", "Diamond", ::diamond),
        style("superscript", "Superscript", ::superscript),
        style("subscript", "Subscript", ::subscript),
        style("tiny", "Tiny", ::tiny)
    )

    val byId: Map<String, FancyStyle> = all.associateBy { it.id }

    private fun style(id: String, name: String, transform: (String) -> String): FancyStyle =
        FancyStyle(id, name, transform("Fancy 123"), transform)
}

