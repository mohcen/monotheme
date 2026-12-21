package io.github.mohcen.monotheme;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SvgSanitizerTest {

    private static final String OPEN = "<svg xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" viewBox=\"0 0 9 9\"";

    @Test
    void keepsShapesAndLocalGradients() {
        String clean = SvgSanitizer.clean(OPEN + "><defs><linearGradient id=\"a\"><stop offset=\"0\" stop-color=\"#fff\"/>"
                + "</linearGradient></defs><path d=\"M0 0h9\" fill=\"url(#a)\"/></svg>");
        assertTrue(clean.contains("url(#a)"));
        assertTrue(clean.contains("M0 0h9"));
        assertTrue(clean.contains("viewBox"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "><script>evil()</script></svg>",
            " onload=\"evil()\"></svg>",
            "><g onclick=\"evil()\"/></svg>",
            "><a xlink:href=\"javascript:evil()\"><path d=\"M0 0\"/></a></svg>",
            "><image href=\"https://evil.example\"/></svg>",
            "><use xlink:href=\"https://evil.example#a\"/></svg>",
            "><foreignObject><body xmlns=\"http://www.w3.org/1999/xhtml\" onload=\"evil()\"/></foreignObject></svg>",
            "><style>@import 'https://evil.example';</style></svg>",
            "><rect style=\"background:url(https://evil.example)\"/></svg>",
            "><rect fill=\"url(https://evil.example/a)\"/></svg>",
            "><rect fill=\"u\\72l(https://evil.example/a)\"/></svg>",
            "><animate attributeName=\"href\" to=\"javascript:evil()\"/></svg>",
            "><!-- evil --></svg>",
            "><?evil evil?></svg>"})
    void dropsActiveContent(String rest) {
        assertFalse(SvgSanitizer.clean(OPEN + rest).contains("evil"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "<svg",
            "<svg/>",
            "<html xmlns=\"http://www.w3.org/1999/xhtml\"/>",
            "<!DOCTYPE svg [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><svg xmlns=\"http://www.w3.org/2000/svg\"><text>&x;</text></svg>"})
    void rejectsAnythingThatIsNotPlainSvg(String value) {
        assertThrows(IllegalArgumentException.class, () -> SvgSanitizer.clean(value));
    }

    @Test
    void rejectsHugeFiles() {
        assertThrows(IllegalArgumentException.class, () -> SvgSanitizer.clean(OPEN + ">" + " ".repeat(60_000) + "</svg>"));
    }
}
