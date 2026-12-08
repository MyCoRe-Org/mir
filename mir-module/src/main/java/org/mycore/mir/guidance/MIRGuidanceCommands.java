/*
 * This file is part of ***  M y C o R e  ***
 * See https://www.mycore.de/ for details.
 *
 * MyCoRe is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MyCoRe is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MyCoRe.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.mycore.mir.guidance;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mycore.common.MCRException;
import org.mycore.datamodel.niofs.MCRPath;
import org.mycore.frontend.cli.annotation.MCRCommand;
import org.mycore.frontend.cli.annotation.MCRCommandGroup;
import org.mycore.resource.MCRResourceHelper;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

@MCRCommandGroup(name = "MIR Guidance Commands")
public class MIRGuidanceCommands {

    private static final Logger LOGGER = LogManager.getLogger();

    @MCRCommand(syntax = "verify guidance file {0} in derivate {1}", order = 20)
    public static void verifyGuidanceDerivate(String guidanceFileName, String derivateIdString) throws Exception {

        MCRPath guidancePath = MCRPath.getPath(derivateIdString, guidanceFileName);
        if (!Files.exists(guidancePath)) {
            throw new MCRException("File " + derivateIdString + "/" + guidanceFileName + " doesn't exist");
        }

        String guidanceXsdPath = "xsd/mir/guidance.xsd";
        URL guidanceXsdUrl = MCRResourceHelper.getResourceUrl(guidanceXsdPath);

        SchemaFactory schemafactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        schemafactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file");
        schemafactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");

        CollectingErrorHandler errorHandler = new CollectingErrorHandler();
        Validator validator = schemafactory.newSchema(guidanceXsdUrl).newValidator();
        validator.setErrorHandler(errorHandler);

        try (InputStream inputStream = Files.newInputStream(guidancePath)) {
            validator.validate(new StreamSource(inputStream, guidancePath.toUri().toString()));
        } catch (SAXException e) {
            throw new MCRException("Parsing of " + derivateIdString + "/" + guidanceFileName + " failed", e);
        }

        for (SAXParseException e : errorHandler.getExceptions()) {
            LOGGER.warn("Invalid guidance file {}/{}#{}: {}",
                derivateIdString, guidanceFileName, e.getLineNumber(), e.getMessage());
        }

    }

    private static class CollectingErrorHandler implements ErrorHandler {

        private final List<SAXParseException> exceptions = new ArrayList<>();

        @Override
        public void warning(SAXParseException exception) {
            exceptions.add(exception);
        }

        @Override
        public void error(SAXParseException exception) {
            exceptions.add(exception);
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            throw exception;
        }

        private List<SAXParseException> getExceptions() {
            return Collections.unmodifiableList(exceptions);
        }

    }

}
