package dev.nkjeff.unitypepro.engine

/**
 * Small deterministic offline starter lexicon.
 * The engine is intentionally network-free; replace/extend this table with
 * a licensed full-frequency dictionary and a lattice decoder in later stages.
 */
class PinyinEngine {
    private val lexicon = mapOf(
        "ni" to listOf("你", "尼", "呢", "泥"),
        "hao" to listOf("好", "号", "浩", "豪"),
        "nihao" to listOf("你好"),
        "wo" to listOf("我", "握", "窝"),
        "shi" to listOf("是", "时", "事", "使", "市"),
        "jie" to listOf("界", "接", "姐", "解"),
        "zhong" to listOf("中", "种", "重"),
        "guo" to listOf("国", "过", "果"),
        "zhongguo" to listOf("中国"),
        "ren" to listOf("人", "认", "任"),
        "gong" to listOf("工", "公", "功"),
        "zhi" to listOf("之", "知", "只", "直"),
        "neng" to listOf("能", " néng"),
        "jin tian" to listOf("今天"),
        "jintian" to listOf("今天"),
        "wo xiang" to listOf("我想"),
        "xiang" to listOf("想", "向", "像", "象"),
        "yan" to listOf("言", "研", "眼"),
        "jiu" to listOf("究", "就", "九"),
        "yanjiu" to listOf("研究")
    )
    fun candidates(input: String): List<String> {
        val key = input.lowercase().filter { it.isLetter() || it == ' ' }.trim()
        return lexicon[key] ?: listOf(input)
    }
    fun best(input: String): String = candidates(input).firstOrNull() ?: input
}
