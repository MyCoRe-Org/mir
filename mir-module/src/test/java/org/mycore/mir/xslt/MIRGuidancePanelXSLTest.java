package org.mycore.mir.xslt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.jdom2.Element;
import org.jdom2.Namespace;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.junit.jupiter.api.Test;
import org.mycore.test.MyCoReTest;

@MyCoReTest
public class MIRGuidancePanelXSLTest extends MIRXSLTFunctionTestCase {

    private static final String XSLT_DIR = "/xslt/mir/guidance-panel/functions/mirguidancepanel-";

    private static final String LABEL_XSL = XSLT_DIR + "label.xsl";
    private static final String REL_PATH_XSL = XSLT_DIR + "rel-path.xsl";
    private static final String REL_PATH_SEGMENT_XSL = XSLT_DIR + "rel-path-segment.xsl";
    private static final String NON_EMPTY_OR_ELSE_XSL = XSLT_DIR + "non-empty-or-else.xsl";
    private static final String CHOOSE_LINK_HREF_XSL = XSLT_DIR + "choose-link-href.xsl";
    private static final String CHOOSE_IMAGE_SRC_XSL = XSLT_DIR + "choose-image-src.xsl";

    private static final List<Element> LABELS = List.of(
        createLabel("fr", "Revue"),
        createLabel("de", "Zeitschrift"),
        createLabel("en", "Journal"));

    @Test
    void testLabelCurrentLanguage() throws Exception {
        assertEquals("Journal", label(LABELS, "en", "de"));
    }

    @Test
    void testLabelFallbackToDefaultLanguage() throws Exception {
        assertEquals("Zeitschrift", label(LABELS, "es", "de"));
    }

    @Test
    void testLabelFallbackToFirstLabel() throws Exception {
        assertEquals("Revue", label(LABELS, "es", "it"));
    }

    @Test
    void testLabelWithoutLabels() throws Exception {
        assertEquals("", label(List.of(), "es", "it"));
    }

    private String label(List<Element> labels, String currentLang, String defaultLang) throws Exception {
        return transformRoot(LABEL_XSL, "test-label",
            labels.stream().map(Element::clone).toList(),
            Map.of("current-lang", currentLang, "default-lang", defaultLang))
            .getRootElement().getTextNormalize();
    }

    private static Element createLabel(String lang, String text) {
        Element label = new Element("label");
        label.setAttribute("lang", lang, Namespace.XML_NAMESPACE);
        label.setText(text);
        return label;
    }

    @Test
    void testRelPath() throws Exception {
        testResults(REL_PATH_XSL);
    }

    @Test
    void testRelPathSegment() throws Exception {
        testResults(REL_PATH_SEGMENT_XSL);
    }

    @Test
    void testNonEmptyOrElse() throws Exception {
        testResults(NON_EMPTY_OR_ELSE_XSL);
    }

    @Test
    void testChooseLinkHref() throws Exception {
        testResults(CHOOSE_LINK_HREF_XSL);
    }

    @Test
    void testChooseImageSrc() throws Exception {
        testResults(CHOOSE_IMAGE_SRC_XSL);
    }

    private void testResults(String nonEmptyOrElseXsl) throws Exception {
        Element results = transformRoot(nonEmptyOrElseXsl, "test", List.of(), Map.of()).getRootElement();
        for (Element result : results.getChildren()) {
            String name = result.getName();
            String actual = result.getAttributeValue("actual");
            String expected = result.getAttributeValue("expected");
            assertEquals(expected, actual, name);
        }
    }

}