package org.mycore.mir.xslt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.mycore.test.MyCoReTest;

@MyCoReTest
public class MIRGuidancePanelXSLTest extends MIRXSLTFunctionTestCase {

    private static final Logger LOGGER = LogManager.getLogger();

    private static final String XSLT_DIR = "/xslt/mir/guidance-panel/functions/mirguidancepanel-";

    @TestFactory
    Stream<DynamicTest> testLabel() throws Exception {
        return testResults("label");
    }

    @TestFactory
    Stream<DynamicTest> testRelPath() throws Exception {
        return testResults("rel-path");
    }

    @TestFactory
    Stream<DynamicTest> testRelPathSegment() throws Exception {
        return testResults("rel-path-segment");
    }

    @TestFactory
    Stream<DynamicTest> testNonEmptyOrElse() throws Exception {
        return testResults("non-empty-or-else");
    }

    @TestFactory
    Stream<DynamicTest> testChooseLinkHref() throws Exception {
        return testResults("choose-link-href");
    }

    @TestFactory
    Stream<DynamicTest> testChooseImageSrc() throws Exception {
        return testResults("choose-image-src");
    }

    private Stream<DynamicTest> testResults(String fileSuffix) throws Exception {
        String filePath = XSLT_DIR + fileSuffix + ".xsl";
        Element results = transformRoot(filePath, "test", List.of(), Map.of()).getRootElement();
        LOGGER.info(new XMLOutputter(Format.getPrettyFormat()).outputString(results));
        List<DynamicTest> dynamicTests = new ArrayList<>(results.getChildren().size());
        for (Element result : results.getChildren()) {
            String name = result.getName();
            String actual = result.getAttributeValue("actual");
            String expected = result.getAttributeValue("expected");
            dynamicTests.add(DynamicTest.dynamicTest(name, () -> assertEquals(expected, actual)));
        }
        return dynamicTests.stream();
    }

}
