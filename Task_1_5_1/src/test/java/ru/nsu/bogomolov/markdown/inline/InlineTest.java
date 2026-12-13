package ru.nsu.bogomolov.markdown.inline;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Проверки элементов внутри строки. */
class InlineTest {

    @Test
    void formatsText() {
        assertEquals("текст", new Text("текст").toString());
        assertEquals("**текст**", new Text.Bold("текст").toString());
        assertEquals("*текст*", new Text.Italic("текст").toString());
        assertEquals("~~текст~~", new Text.Strikethrough("текст").toString());
    }

    @Test
    void keepsBackticksInsideCode() {
        assertEquals("`x + 1`", new Text.Code("x + 1").toString());
        assertEquals("``a`b``", new Text.Code("a`b").toString());
        assertEquals("`` `x ``", new Text.Code("`x").toString());
        assertEquals("``` x`` ```", new Text.Code("x``").toString());
    }

    @Test
    void createsLinkAndImage() {
        assertEquals("[Сайт](https://nsu.ru)", new Link("Сайт", "https://nsu.ru").toString());
        assertEquals("![Логотип](logo.png)", new Image("Логотип", "logo.png").toString());
    }
}
