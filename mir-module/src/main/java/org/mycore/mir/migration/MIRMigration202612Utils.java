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

package org.mycore.mir.migration;

import java.io.InputStream;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jdom2.Document;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.jdom2.transform.JDOMResult;
import org.jdom2.transform.JDOMSource;
import org.mycore.common.MCRException;
import org.mycore.common.xsl.MCRErrorListener;
import org.mycore.common.xsl.MCRXSLTProcessor;
import org.mycore.common.xsl.MCRXSLTProcessorRegistry;
import org.mycore.datamodel.classifications2.MCRCategLinkService;
import org.mycore.datamodel.classifications2.MCRCategory;
import org.mycore.datamodel.classifications2.MCRCategoryDAO;
import org.mycore.datamodel.classifications2.MCRCategoryID;
import org.mycore.datamodel.classifications2.MCRLabel;
import org.mycore.datamodel.classifications2.impl.MCRCategoryImpl;
import org.mycore.datamodel.metadata.MCRBase;
import org.mycore.datamodel.metadata.MCRDerivate;
import org.mycore.datamodel.metadata.MCRMetaClassification;
import org.mycore.datamodel.metadata.MCRMetadataManager;
import org.mycore.datamodel.metadata.MCRObjectID;
import org.mycore.datamodel.niofs.MCRPath;
import org.mycore.frontend.cli.MCRBasicCommands;
import org.mycore.frontend.cli.annotation.MCRCommand;
import org.mycore.frontend.cli.annotation.MCRCommandGroup;
import org.mycore.mir.alias.MIRAliasConfig;
import org.mycore.resource.MCRResourceHelper;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

@MCRCommandGroup(name = "MIR migration 2026.12")
public class MIRMigration202612Utils {

    private static final Logger LOGGER = LogManager.getLogger();

    private static final String FLAG_TYPE = "MIR migration 2026.12";

    private static final String FLAG_VALUE = "ongoing";

    @MCRCommand(syntax = "create guidance derivate type", order = 50)
    public static void createGuidanceDerivateType() {

        MCRCategoryID derivateTypesCategoryId = new MCRCategoryID("derivate_types");
        MCRCategoryID guidanceCategoryId = new MCRCategoryID("derivate_types", "guidance");
        MCRCategoryID navigationCategoryId = new MCRCategoryID("derivate_types", "navigation");

        MCRCategoryDAO categoryDAO = MCRCategoryDAO.obtainInstance();
        MCRCategory guidanceCategory = categoryDAO.getCategory(guidanceCategoryId, 0);
        MCRCategory navigationCategory = categoryDAO.getCategory(navigationCategoryId, 0);

        if (guidanceCategory != null) {
            LOGGER.info("Derivate type 'guidance' already created");
            return;
        }

        LOGGER.info("Creating derivate type 'guidance'");

        guidanceCategory = new MCRCategoryImpl();
        guidanceCategory.setId(guidanceCategoryId);

        if (navigationCategory != null) {

            String de = navigationCategory.getLabel("de").map(MCRLabel::getText).orElse("");
            String en = navigationCategory.getLabel("en").map(MCRLabel::getText).orElse("");

            // use new labels for 'de' and 'en', if they equal 'Navigation', copy all other labels
            for (MCRLabel label : navigationCategory.getLabels()) {
                if ("de".equals(label.getLang()) && "Navigation".equals(de)) {
                    guidanceCategory.getLabels().add(new MCRLabel("de", "Wegweisung", null));
                } else if ("en".equals(label.getLang()) && "Navigation".equals(en)) {
                    guidanceCategory.getLabels().add(new MCRLabel("en", "Guidance", null));
                } else {
                    guidanceCategory.getLabels().add(label.clone());
                }
            }

        } else {

            guidanceCategory.getLabels().add(new MCRLabel("de", "Wegweisung", null));
            guidanceCategory.getLabels().add(new MCRLabel("en", "Guidance", null));

        }

        categoryDAO.addCategory(derivateTypesCategoryId, guidanceCategory);

        LOGGER.info("Created derivate type 'guidance'");

    }

    @MCRCommand(syntax = "select navigation derivates", order = 75)
    public static void selectNavigationDerivates() {

        Collection<String> derivateIds = getDerivateIdsForDerivateWithType("navigation");

        LOGGER.info("Selected {}", String.join(", ", derivateIds));
        MCRBasicCommands.setSelectedValues(new ArrayList<>(derivateIds));

    }

    @MCRCommand(syntax = "verify navigation derivate {0}", order = 50)
    public static void verifyNavigationDerivate(String derivateIdString) throws Exception {

        checkFileStatus(derivateIdString);

        MCRPath navigationPath = MCRPath.getPath(derivateIdString, "navigation.xml");

        String navigationXsdPath = "xsd/mir/migration/navigation.xsd";
        URL navigationXsdUrl = MCRResourceHelper.getResourceUrl(navigationXsdPath);

        SchemaFactory schemafactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        schemafactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file");
        schemafactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");

        CollectingErrorHandler errorHandler = new CollectingErrorHandler();
        Validator validator = schemafactory.newSchema(navigationXsdUrl).newValidator();
        validator.setErrorHandler(errorHandler);

        try (InputStream inputStream = Files.newInputStream(navigationPath)) {
            validator.validate(new StreamSource(inputStream, navigationPath.toUri().toString()));
        } catch (SAXException e) {
            throw new MCRException("Parsing of " + derivateIdString + "/navigation.xml failed", e);
        }

        for (SAXParseException e : errorHandler.getExceptions()) {
            LOGGER.warn("Invalid navigation file {}/navigation.xml#{}: {}",
                derivateIdString, e.getLineNumber(), e.getMessage());
        }

    }

    @MCRCommand(syntax = "select navigation derivates without ongoing migration", order = 50)
    public static void selectNavigationDerivatesWithoutOngoingMigration() {

        List<String> derivateIds = getDerivateIdsForDerivateWithType("navigation")
            .stream()
            .filter(derivateId -> {
                MCRDerivate derivate = MCRMetadataManager.retrieveMCRDerivate(MCRObjectID.getInstance(derivateId));
                return derivate.getService().getFlags(FLAG_TYPE).isEmpty();
            }).toList();

        LOGGER.info("Selected {}", String.join(", ", derivateIds));
        MCRBasicCommands.setSelectedValues(derivateIds);

    }

    @MCRCommand(syntax = "start migration of navigation derivate {0}", order = 50)
    public static void startMigrationOfNavigationDerivate(String derivateIdString) {

        MCRObjectID derivateId = MCRObjectID.getInstance(derivateIdString);
        MCRDerivate derivate = MCRMetadataManager.retrieveMCRDerivate(derivateId);

        if (migrationIsOngoing(derivate)) {
            LOGGER.info("Migration of derivate {} is already ongoing", derivateIdString);
            return;
        }

        checkFileStatus(derivateIdString);

        List<MCRMetaClassification> classifications = derivate.getDerivate().getClassifications();
        classifications.forEach(classification -> {
            if (classification.getClassId().equals("derivate_types")) {
                if (classification.getCategId().equals("navigation")) {
                    classification.setValue("derivate_types", "guidance");
                }
            }
        });

        derivate.getService().addFlag(FLAG_TYPE, FLAG_VALUE);

        try {
            MCRMetadataManager.update(derivate);
        } catch (Exception e) {
            throw new MCRException("Failed to update derivate type of derivate " + derivateIdString, e);
        }

    }

    @MCRCommand(syntax = "select navigation derivates with ongoing migration", order = 50)
    public static void selectNavigationDerivatesWithOngoingMigration() {

        List<String> derivateIds = getDerivateIdsForDerivateWithType("guidance")
            .stream()
            .filter(derivateId -> {
                MCRDerivate derivate = MCRMetadataManager.retrieveMCRDerivate(MCRObjectID.getInstance(derivateId));
                return !derivate.getService().getFlags(FLAG_TYPE).isEmpty();
            }).toList();

        LOGGER.info("Selected {}", String.join(", ", derivateIds));
        MCRBasicCommands.setSelectedValues(derivateIds);

    }

    @MCRCommand(syntax = "continue migration of navigation derivate {0}", order = 50)
    public static void continueMigrationOfNavigationDerivate(String derivateIdString) throws Exception {

        MCRObjectID derivateId = MCRObjectID.getInstance(derivateIdString);
        MCRDerivate derivate = MCRMetadataManager.retrieveMCRDerivate(derivateId);

        if (!migrationIsOngoing(derivate)) {
            LOGGER.info("Migration of derivate {} is not ongoing", derivateIdString);
            return;
        }

        checkMigrationFlag(derivate);

        MCRPath navigationPath = MCRPath.getPath(derivateIdString, "navigation.xml");
        MCRPath guidancePath = MCRPath.getPath(derivateIdString, "guidance.xml");

        if (Files.exists(guidancePath)) {
            LOGGER.info("Navigation document {}/navigation.xml already migrated", derivateIdString);
            return;
        }

        if (!Files.exists(navigationPath)) {
            throw new MCRException("Cannot migrate " + derivateIdString + "/navigation.xml to guidance.xml"
                + " because navigation.xml doesn't exist.");
        }

        LOGGER.info("Parsing file {}/navigation.xml", derivateIdString);
        String navigationXml = Files.readString(navigationPath, StandardCharsets.UTF_8);
        Document navigationDocument = new SAXBuilder().build(new StringReader(navigationXml));

        if (!navigationDocument.getRootElement().getName().equals("item")) {
            throw new MCRException("Content of " + derivateIdString + "/navigation.xml is not a navigation document.");
        }

        Document guidanceDocument = transformNavigationDocument(navigationDocument, derivateIdString);

        LOGGER.info("Writing file {}/guidance.xml", derivateIdString);
        String guidanceXml = new XMLOutputter(Format.getPrettyFormat()).outputString(guidanceDocument);
        Files.writeString(guidancePath, guidanceXml, StandardCharsets.UTF_8);

    }

    @MCRCommand(syntax = "finish migration of navigation derivate {0}", order = 50)
    public static void finishMigrationOfNavigationDerivate(String derivateIdString) throws Exception {

        MCRObjectID derivateId = MCRObjectID.getInstance(derivateIdString);
        MCRDerivate derivate = MCRMetadataManager.retrieveMCRDerivate(derivateId);

        if (!migrationIsOngoing(derivate)) {
            LOGGER.info("Migration of derivate {} is not ongoing", derivateIdString);
            return;
        }

        checkMigrationFlag(derivate);

        MCRPath guidancePath = MCRPath.getPath(derivateIdString, "guidance.xml");

        if (!Files.exists(guidancePath)) {
            throw new MCRException("Cannot set " + derivateIdString + "/guidance.xml as main document"
                + " because guidance.xml doesn't exist.");
        }

        LOGGER.info("Parsing file {}/guidance.xml", derivateIdString);
        String guidanceXml = Files.readString(guidancePath, StandardCharsets.UTF_8);
        Document guidanceDocument = new SAXBuilder().build(new StringReader(guidanceXml));

        if (!guidanceDocument.getRootElement().getName().equals("guidance")) {
            throw new MCRException("Content of " + derivateIdString + "/guidance.xml is not a guidance document.");
        }

        derivate.getDerivate().getInternals().setMainDoc("guidance.xml");
        derivate.getService().removeFlags(FLAG_TYPE);

        MCRMetadataManager.update(derivate);

    }

    @MCRCommand(syntax = "select guidance derivates", order = 50)
    public static void selectGuidanceDerivates() {

        Collection<String> guidanceDerivateIds = getDerivateIdsForDerivateWithType("guidance");

        LOGGER.info("Selected {}", String.join(", ", guidanceDerivateIds));
        MCRBasicCommands.setSelectedValues(new ArrayList<>(guidanceDerivateIds));

    }

    @MCRCommand(syntax = "delete navigation.xml from guidance derivate {0}", order = 50)
    public static void deleteGuidanceDerivateNavigationDocument(String derivateIdString) throws Exception {

        MCRPath navigationPath = MCRPath.getPath(derivateIdString, "navigation.xml");

        if (!Files.exists(navigationPath)) {
            LOGGER.info("Navigation file {}/navigation.xml already deleted", derivateIdString);
            return;
        }

        LOGGER.info("Deleting file {}/navigation.xml", derivateIdString);
        Files.delete(navigationPath);
        LOGGER.info("Deleted file {}/navigation.xml", derivateIdString);

    }

    @MCRCommand(syntax = "delete navigation derivate type", order = 50)
    public static void deleteNavigationDerivateType() {

        MCRCategoryID navigationCategoryId = new MCRCategoryID("derivate_types", "navigation");

        MCRCategoryDAO categoryDAO = MCRCategoryDAO.obtainInstance();
        MCRCategory navigationCategory = categoryDAO.getCategory(navigationCategoryId, 0);

        if (navigationCategory == null) {
            LOGGER.info("Derivate type 'navigation' already deleted");
            return;
        }

        MCRCategLinkService categoryLinkService = MCRCategLinkService.obtainInstance();
        if (categoryLinkService.hasLink(navigationCategory)) {
            LOGGER.info("Derivate type 'navigation' still has links");
            return;
        }

        LOGGER.info("Deleting derivate type 'navigation'");
        categoryDAO.deleteCategory(navigationCategoryId);
        LOGGER.info("Deleted derivate type 'navigation'");

    }

    private static Collection<String> getDerivateIdsForDerivateWithType(String type) {

        MCRCategoryID categoryId = new MCRCategoryID("derivate_types", type);
        MCRCategLinkService categoryLinkService = MCRCategLinkService.obtainInstance();

        return categoryLinkService.getLinksFromCategoryForType(categoryId, "derivate");

    }

    private static boolean migrationIsOngoing(MCRDerivate derivate) {

        return !derivate.getService().getFlags(FLAG_TYPE).isEmpty();

    }

    private static void checkFileStatus(String derivateIdString) {

        MCRPath navigationPath = MCRPath.getPath(derivateIdString, "navigation.xml");
        MCRPath guidancePath = MCRPath.getPath(derivateIdString, "guidance.xml");

        if (!Files.exists(navigationPath)) {
            throw new MCRException("File " + derivateIdString + "/navigation.xml doesn't exist");
        }

        if (Files.exists(guidancePath)) {
            throw new MCRException("File " + derivateIdString + "/guidance.xml already exists");
        }
    }

    private static void checkMigrationFlag(MCRDerivate derivate) {

        List<String> flags = derivate.getService().getFlags(FLAG_TYPE);

        if (flags.size() != 1 || !flags.getFirst().equals(FLAG_VALUE)) {
            throw new MCRException("Cannot migrate " + derivate.getId() + " because the migration is not ongoing.");
        }

    }

    private static Document transformNavigationDocument(Document xml, String derivateId) throws Exception {

        String xsltPath = "xslt/mir/migration/navigation2guidance.xsl";
        Source xslt = new StreamSource(MCRResourceHelper.getResourceAsStream(xsltPath));

        MCRXSLTProcessor processor = MCRXSLTProcessorRegistry.obtainInstance().getProcessor("saxon");

        MCRObjectID objectId = MCRMetadataManager.getObjectId(MCRObjectID.getInstance(derivateId));
        MCRBase object = MCRMetadataManager.retrieveMCRObject(objectId);

        Optional<String> firstAliasPrefix = MIRAliasConfig.getPrefixes().stream().findFirst();
        Optional<String> alias = object.getService().getFlags("alias").stream().findFirst();
        boolean aliasEnabled = MIRAliasConfig.isEnabled() && firstAliasPrefix.isPresent() && alias.isPresent();

        Transformer transformer = processor.newTransformer(xslt);
        transformer.setErrorListener(new MCRErrorListener());
        transformer.setParameter("derivate-id", derivateId);
        transformer.setParameter("alias-enabled", aliasEnabled);
        if (aliasEnabled) {
            transformer.setParameter("alias-path", firstAliasPrefix.get() + "/" + alias.get() + "/");
        }

        JDOMResult result = new JDOMResult();
        transformer.transform(new JDOMSource(xml), result);
        return new Document(result.getResult());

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
