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

import java.io.StringReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.jdom2.Document;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.jdom2.transform.JDOMSource;
import org.mycore.common.MCRException;
import org.mycore.datamodel.niofs.MCRPath;
import org.mycore.frontend.cli.annotation.MCRCommand;
import org.mycore.frontend.cli.annotation.MCRCommandGroup;
import org.mycore.resource.MCRResourceHelper;

@MCRCommandGroup(name = "MIR Guidance Commands")
public class MIRGuidanceCommands {

    @MCRCommand(syntax = "verify guidance file {0} in derivate {1}", order = 20)
    public static void verifyGuidanceDerivate(String guidanceFileName, String derivateIdString) throws Exception {

        MCRPath guidancePath = MCRPath.getPath(derivateIdString, guidanceFileName);
        if (!Files.exists(guidancePath)) {
            throw new MCRException("File " + derivateIdString + "/" + guidanceFileName + " doesn't exist");
        }

        Document guidanceDocument;
        try {
            String navigationXml = Files.readString(guidancePath, StandardCharsets.UTF_8);
            guidanceDocument = new SAXBuilder().build(new StringReader(navigationXml));
        } catch (JDOMException e) {
            throw new MCRException("Parsing of " + derivateIdString + "/" + guidanceFileName + " failed", e);
        }

        String guidanceXsdPath = "xsd/mir/guidance.xsd";
        URL guidanceXsdUrl = MCRResourceHelper.getResourceUrl(guidanceXsdPath);

        SchemaFactory schemafactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        schemafactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file");
        schemafactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");

        Schema schema = schemafactory.newSchema(guidanceXsdUrl);
        Validator validator = schema.newValidator();

        try {
            validator.validate(new JDOMSource(guidanceDocument));
        } catch (Exception e) {
            throw new MCRException("Validation of " + derivateIdString + "/" + guidanceFileName + " failed", e);
        }

    }

}
