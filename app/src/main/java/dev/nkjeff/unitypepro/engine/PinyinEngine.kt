package dev.nkjeff.unitypepro.engine

/**
 * Deterministic offline phrase decoder.
 *
 * It segments concatenated pinyin against a compact phrase lexicon and ranks
 * complete paths. This is a small starter dictionary, not a claim of parity
 * with a production IME corpus; user-learned phrases are ranked separately.
 */
class PinyinEngine {
    private data class Entry(val pinyin: String, val text: String, val weight: Int)
    private data class Path(val text: String, val score: Int)

    private val entries = listOf(
        Entry("woxiangyanjiuyixiarengongzhineng", "我想研究一下人工智能", 10000),
        Entry("nihao", "你好", 1200),
        Entry("zaijian", "再见", 1100),
        Entry("xiexie", "谢谢", 1100),
        Entry("meiguanxi", "没关系", 1100),
        Entry("duibuqi", "对不起", 1100),
        Entry("zaoshanghao", "早上好", 1100),
        Entry("wanshanghao", "晚上好", 1100),
        Entry("woxiang", "我想", 1050),
        Entry("women", "我们", 1050),
        Entry("nimen", "你们", 1000),
        Entry("tamen", "他们", 1000),
        Entry("jintian", "今天", 1100),
        Entry("mingtian", "明天", 1050),
        Entry("zuotian", "昨天", 1050),
        Entry("xianzai", "现在", 1050),
        Entry("yihou", "以后", 1000),
        Entry("yijing", "已经", 1050),
        Entry("keyi", "可以", 1050),
        Entry("bukeyi", "不可以", 1050),
        Entry("buxing", "不行", 1000),
        Entry("haode", "好的", 1050),
        Entry("zhidao", "知道", 1050),
        Entry("buzhidao", "不知道", 1050),
        Entry("wenti", "问题", 1050),
        Entry("shijian", "时间", 1050),
        Entry("zhongguo", "中国", 1150),
        Entry("zhongwen", "中文", 1100),
        Entry("yingwen", "英文", 1050),
        Entry("shouji", "手机", 1050),
        Entry("diannao", "电脑", 1050),
        Entry("wangluo", "网络", 1000),
        Entry("rengongzhineng", "人工智能", 1250),
        Entry("jixuexi", "机器学习", 1200),
        Entry("shenme", "什么", 1050),
        Entry("weishenme", "为什么", 1100),
        Entry("zenme", "怎么", 1000),
        Entry("zenmeyang", "怎么样", 1050),
        Entry("yixia", "一下", 1000),
        Entry("yidian", "一点", 950),
        Entry("feichang", "非常", 1000),
        Entry("bijiao", "比较", 950),
        Entry("xianzai", "现在", 1050),
        Entry("gongzuo", "工作", 1000),
        Entry("shenghuo", "生活", 1000),
        Entry("xuexi", "学习", 1050),
        Entry("yanjiu", "研究", 1100),
        Entry("kaifa", "开发", 1000),
        Entry("ruanjian", "软件", 1050),
        Entry("yingyong", "应用", 1000),
        Entry("shuju", "数据", 1000),
        Entry("moxing", "模型", 1000),
        Entry("suanfa", "算法", 1000),
        Entry("shezhi", "设置", 1000),
        Entry("yonghu", "用户", 950),
        Entry("wode", "我的", 1050),
        Entry("nide", "你的", 1000),
        Entry("women", "我们", 1050),
        Entry("wo", "我", 900),
        Entry("ni", "你", 900),
        Entry("ta", "他", 850),
        Entry("shi", "是", 900),
        Entry("bu", "不", 900),
        Entry("de", "的", 900),
        Entry("le", "了", 850),
        Entry("zai", "在", 850),
        Entry("you", "有", 850),
        Entry("he", "和", 800),
        Entry("ren", "人", 800),
        Entry("hao", "好", 850),
        Entry("ma", "吗", 800),
        Entry("men", "们", 750),
        Entry("zhong", "中", 800),
        Entry("guo", "国", 800),
        Entry("wen", "文", 750),
        Entry("zi", "字", 750),
        Entry("ai", "爱", 800),
        Entry("xiang", "想", 850),
        Entry("kan", "看", 800),
        Entry("ting", "听", 800),
        Entry("shuo", "说", 800),
        Entry("chi", "吃", 800),
        Entry("he", "和", 800),
        Entry("lai", "来", 800),
        Entry("qu", "去", 800),
        Entry("xue", "学", 750),
        Entry("sheng", "生", 750),
        Entry("neng", "能", 850),
        Entry("zhi", "知", 800),
        Entry("gong", "工", 750),
        Entry("cheng", "成", 750),
        Entry("shi", "时", 780),
        Entry("jie", "界", 780),
        Entry("hao", "号", 700),
        Entry("yan", "研", 700),
        Entry("jiu", "究", 700)
    ).distinctBy { it.pinyin to it.text }

    private val byFirstChar = entries.groupBy { it.pinyin.first() }

    fun candidates(input: String): List<String> {
        val key = normalize(input)
        if (key.isEmpty()) return emptyList()
        val paths = Array(key.length + 1) { mutableListOf<Path>() }
        paths[key.length].add(Path("", 0))
        for (i in key.length - 1 downTo 0) {
            val possible = mutableListOf<Path>()
            for (entry in byFirstChar[key[i]].orEmpty()) {
                if (!key.startsWith(entry.pinyin, i)) continue
                val next = i + entry.pinyin.length
                for (tail in paths[next]) {
                    possible += Path(entry.text + tail.text, entry.weight + (entry.pinyin.length * 40) + tail.score)
                }
            }
            // Preserve a visible fallback for unknown syllable sequences.
            for (tail in paths[i + 1]) {
                possible += Path(key.substring(i, i + 1) + tail.text, -500 + tail.score)
            }
            paths[i] = possible
                .groupBy { it.text }
                .values.map { group -> group.maxBy { it.score } }
                .sortedByDescending { it.score }
                .take(512).toMutableList()
        }
        return paths[0].map { it.text }.distinct().take(8)
    }

    fun best(input: String): String = candidates(input).firstOrNull() ?: input

    private fun normalize(input: String): String =
        input.lowercase().filter { it in 'a'..'z' }
}
