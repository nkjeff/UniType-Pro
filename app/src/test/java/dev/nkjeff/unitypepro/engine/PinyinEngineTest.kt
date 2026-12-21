package dev.nkjeff.unitypepro.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class PinyinEngineTest {
    private val engine = PinyinEngine()

    @Test
    fun decodesCommonWordsOffline() {
        assertEquals("你好", engine.best("nihao"))
        assertEquals("中国", engine.best("zhongguo"))
    }

    @Test
    fun combinesPhrasesIntoLongSentence() {
        assertEquals("我想研究一下人工智能", engine.best("woxiangyanjiuyixiarengongzhineng"))
    }

    @Test
    fun acceptsSeparatedPinyin() {
        assertEquals("今天", engine.best("jin tian"))
    }
}
