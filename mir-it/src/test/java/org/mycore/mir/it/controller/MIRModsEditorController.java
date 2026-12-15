package org.mycore.mir.it.controller;

import java.util.AbstractMap;
import java.util.List;
import java.util.stream.IntStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mycore.common.selenium.drivers.MCRWebdriverWrapper;
import org.mycore.mir.it.model.MIRAbstract;
import org.mycore.mir.it.model.MIRAccess;
import org.mycore.mir.it.model.MIRDNBClassification;
import org.mycore.mir.it.model.MIRGenre;
import org.mycore.mir.it.model.MIRIdentifier;
import org.mycore.mir.it.model.MIRInstitutes;
import org.mycore.mir.it.model.MIRLanguage;
import org.mycore.mir.it.model.MIRLicense;
import org.mycore.mir.it.model.MIRStatus;
import org.mycore.mir.it.model.MIRTitleInfo;
import org.mycore.mir.it.model.MIRTypeOfResource;
import org.mycore.mir.it.tests.MIRTestData;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class MIRModsEditorController extends MIREditorController {

    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Name of the search provider whose first hit is applied by {@link #searchAndApplyPerson(String, String)}.
     */
    private static final String LOBID_PROVIDER = "Lobid";

    public MIRModsEditorController(MCRWebdriverWrapper driver, String baseURL) {
        super(driver, baseURL);
    }

    public void setTitleInfo(List<MIRTitleInfo> titleInfos) {
        if (titleInfos.size() > 0) {
            if (titleInfos.size() > 1) {
                IntStream.range(1, titleInfos.size()).forEach((n) -> clickRepeaterAndWait("mods:titleInfo",
                    ".//textarea[contains(@name, 'mods:titleInfo[" + (n + 1) + "]/mods:title')]"));
            }

            IntStream.range(0, titleInfos.size()).forEach(i -> {
                String baseXP = "mods:titleInfo[" + (i + 1) + "]/";
                MIRTitleInfo titleInfo = titleInfos.get(i);

                String nonSort = titleInfo.getNonSort();
                if (nonSort != null) {
                    setInputText(baseXP + "mods:nonSort", nonSort);
                }

                setLang(baseXP, titleInfo.getLang().getValue());

                WebElement selectTypeElement = driver
                    .waitAndFindElement(By.xpath(".//select[contains(@name, '" + baseXP + "@type" + "')]"));
                new Select(selectTypeElement).selectByValue(titleInfo.getTitleType().getValue());

                String title = titleInfo.getTitle();
                if (title != null) {
                    setTextAreaText(baseXP + "mods:title", title);
                }

                String subTitle = titleInfo.getSubTitle();
                if (subTitle != null) {
                    setTextAreaText(baseXP + "mods:subTitle", subTitle);
                }
            });
        }
    }

    public void setTitleAndTranslation(String title, String subTitle, String translatedTitle, String translatedSubTitle,
        MIRLanguage language) {
        setInputText("mods:titleInfo[1]/mods:title", title);
        setInputText("mods:titleInfo[1]/mods:subTitle", subTitle);
        setInputText("mods:titleInfo[2]/mods:title", translatedTitle);
        setInputText("mods:titleInfo[2]/mods:subTitle", translatedSubTitle);
        setLang("mods:titleInfo[2]/", language.getValue());

    }

    public void setOpenAIRE(String searchTrigger, String fullName) {
        WebElement nameElement = driver.waitAndFindElement(By.id("name"), ExpectedConditions::elementToBeClickable);
        // name should be changed in future
        nameElement.clear();
        nameElement.click();
        nameElement.sendKeys(searchTrigger);
        nameElement.sendKeys(Keys.SPACE);
        nameElement.click();

        // waitAndFindElements polls until the typeahead rendered its suggestions
        driver.waitAndFindElements(By.xpath(".//ul[contains(@class,'typeahead')]/li/a")).stream()
            .filter(e -> e.getText().contains(fullName)).limit(1).forEach(WebElement::click);
    }

    public void setTitle(String title) {
        setInputText("mods:title", title);
    }

    public void setTitleAbbreviated(String title) {
        setInputText("mods:titleInfo[2]/mods:title", title);
    }

    public void setSubTitle(String subTitle) {
        setInputText("mods:subTitle", subTitle);
    }

    public void setPlaceTerm(String placeTerm) {
        setInputText("mods:placeTerm", placeTerm);
    }

    public void setPublisher(String publisher) {
        setInputText("mods:publisher", publisher);
    }

    public void setEdition(String edition) {
        setInputText("mods:edition", edition);
    }

    public void setAbstract(String _abstract) {
        setHTMLAreaText("mods:abstract", _abstract);
    }

    public void setAbstracts(List<MIRAbstract> abstracts) {
        if (abstracts.size() > 0) {
            if (abstracts.size() > 1) {
                IntStream.range(1, abstracts.size()).forEach((n) -> clickRepeaterAndWait("mods:abstract",
                    ".//input[contains(@name, 'mods:abstract[" + (n + 1) + "]')]"));
            }

            IntStream.range(0, abstracts.size()).forEach(i -> {
                String xp = "mods:abstract[" + (i + 1) + "]";
                MIRAbstract anAbstract = abstracts.get(i);
                setLang(xp + "/", anAbstract.language().getValue());
                if (anAbstract.text()) {
                    setHTMLAreaText(xp, anAbstract.textOrLink());
                } else {
                    setInputText(xp + "/@xlink:href", anAbstract.textOrLink());
                }
            });
        }
    }

    public void setTypeOfResource(MIRTypeOfResource typeOfResource) {
        Select resourceSelect = new Select(
            driver.waitAndFindElement(By.xpath(".//select[contains(@name, 'mods:typeOfResource[1]/@mcr:categId')]")));
        resourceSelect.selectByValue(typeOfResource.getValue());
    }

    public void setTypeOfResources(List<MIRTypeOfResource> typeOfResources) {
        if (typeOfResources.size() > 0) {
            if (typeOfResources.size() > 1) {
                IntStream.range(1, typeOfResources.size()).forEach((n) -> clickRepeaterAndWait("mods:typeOfResource",
                    ".//select[contains(@name, 'mods:typeOfResource[" + (n + 1) + "]/@mcr:categId')]"));
            }

            IntStream.range(0, typeOfResources.size()).forEach(i -> {
                String xp = "mods:typeOfResource[" + (i + 1) + "]/@mcr:categId";
                MIRTypeOfResource typeOfResource = typeOfResources.get(i);
                new Select(driver.waitAndFindElement(By.xpath(".//select[contains(@name, '" + xp + "')]")))
                    .selectByValue(typeOfResource.getValue());
            });

        }
    }

    public void setConference(String conference) {
        String xpath = ".//input[contains(@placeholder, 'Titel der Konferenz ggf. mit Ort und Jahr oder Datum') and contains(@name,'mods:namePart')]";
        WebElement inputElement = driver.waitAndFindElement(By.xpath(xpath));
        inputElement.clear();
        inputElement.sendKeys(conference);
    }

    public void setGenres(List<MIRGenre> genres) {
        if (genres.size() > 0) {
            if (genres.size() > 1) {
                IntStream.range(1, genres.size()).forEach((n) -> clickRepeaterAndWait("mods:genre",
                    ".//select[contains(@name, 'mods:genre[" + (n + 1) + "]/@valueURIxEditor')]"));
            }

            IntStream.range(0, genres.size()).forEach(i -> {
                String xp = "mods:genre[" + (i + 1) + "]/@valueURIxEditor";
                MIRGenre currentLang = genres.get(i);
                new Select(driver.waitAndFindElement(By.xpath(".//select[contains(@name, '" + xp + "')]")))
                    .selectByValue(currentLang.getValue());
            });

        }
    }

    public void setLanguages(List<MIRLanguage> langs) {
        if (langs.size() > 0) {
            if (langs.size() > 1) {
                IntStream.range(1, langs.size()).forEach((n) -> clickRepeaterAndWait("mods:language",
                    ".//select[contains(@name, 'mods:language[" + (n + 1) + "]/mods:languageTerm')]"));
            }

            IntStream.range(0, langs.size()).forEach(i -> {
                String selectXP = "mods:language[" + (i + 1) + "]/mods:languageTerm";
                MIRLanguage currentLang = langs.get(i);
                String langSelectID = driver.waitAndFindElement(
                    By.xpath(".//select[contains(@name, '" + selectXP + "')]")).getAttribute("id");
                driver.waitAndFindElement(By.xpath(".//span[contains(@id, '" + langSelectID + "')]")).click();
                driver.waitAndFindElement(By.className("select2-search__field")).clear();
                driver.waitAndFindElement(By.className("select2-search__field")).sendKeys(currentLang.getValue());
                StaleElementReferenceException e;
                do {
                    try {
                        e = null;
                        driver.waitAndFindElement(By.xpath(
                            ".//li[contains(@class, 'select2-results__option') and contains(normalize-space(text()),'"
                                + currentLang.getValue() + "')]"))
                            .click();
                    } catch (StaleElementReferenceException e2) {
                        e = e2;
                    }
                } while (e != null);
            });
        }
    }

    public void setInstitution(MIRInstitutes institution) {
        new Select(driver.waitAndFindElement(
            By.xpath(".//select[contains(@name, 'mods:name') and option/@value='" + institution.getValue() + "']")))
                .selectByValue(institution.getValue());
    }

    public void setStatus(MIRStatus status) {
        new Select(driver.waitAndFindElement(
            By.xpath(
                ".//select[contains(@name, '/servstate') and option/@value='" + status.getValue() + "']")))
                    .selectByValue(status.getValue());
    }

    public void setIdentifier(List<AbstractMap.Entry<MIRIdentifier, String>> typeIdentifierList) {
        setIdentifier(typeIdentifierList, 1, 0);
    }

    public void setIdentifier(List<AbstractMap.Entry<MIRIdentifier, String>> typeIdentifierList, int existing,
        int nonRepeaterExisting) {
        if (typeIdentifierList.size() > 0) {
            if (typeIdentifierList.size() > (existing)) {
                IntStream.range(1, typeIdentifierList.size()).forEach(n -> clickRepeaterAndWait("mods:identifier",
                    ".//input[contains(@name, 'mods:identifier[" + (n + existing + nonRepeaterExisting) + "]')]"));
            }

            IntStream.range(nonRepeaterExisting, nonRepeaterExisting + typeIdentifierList.size()).forEach(i -> {
                String selectXP =  "mods:identifier[" + (i + 1) + "]/@type";
                String inputXP = "mods:mods[1]/mods:identifier[" + (i + 1) + "]";
                MIRIdentifier mirIdentifier = typeIdentifierList.get(i - nonRepeaterExisting).getKey();
                String identifierValue = typeIdentifierList.get(i - nonRepeaterExisting).getValue();
                new Select(driver.waitAndFindElement(By.xpath(".//select[contains(@name, '" + selectXP + "')]")))
                    .selectByValue(mirIdentifier.toString());
                setInputText(inputXP, identifierValue);
            });
        }
    }

    public void setTopics(List<String> topics) {
        if (topics.size() > 0) {

            IntStream.range(0, topics.size()).forEach((i) -> {
                String appBaseXPath = ".//input[contains(@name, 'mods:subjectXML[" + (i + 1)
                    + "]')]/following-sibling::div[contains(@class, 'editorToolsApp')]";
                String searchInputXPath = appBaseXPath + "//input[contains(@class, 'search-topic')]";

                if(i > 0) {
                    clickRepeaterAndWait("mods:subjectXML", searchInputXPath);
                }

                WebElement searchInput = driver.waitAndFindElement(By.xpath(searchInputXPath));
                searchInput.click();
                searchInput.sendKeys(topics.get(i));
                searchInput.sendKeys(Keys.ENTER);

                String searchAddCustomXPath = appBaseXPath + "//button[contains(@class, 'search-add-custom')]";
                WebElement searchAddCustom = driver.waitAndFindElement(By.xpath(searchAddCustomXPath));
                searchAddCustom.click();;

                WebElement selectElement = driver
                    .waitAndFindElement(By.xpath(appBaseXPath + "//select[contains(@class, 'custom-type-select')]"));
                new Select(selectElement).selectByValue("Topic");
                WebElement topicInput = driver.waitAndFindElement(
                    By.xpath(appBaseXPath + "//input[contains(@id, 'topic') and contains(@class, 'form-control')]"));
                topicInput.clear();
                topicInput.sendKeys(topics.get(i));
                // the add button is bound to the validity of the entered subject, so it enables itself
                // as soon as the editor tools app accepted the input
                driver.waitAndFindElement(By.xpath(appBaseXPath + "//button[contains(@class, 'custom-add')]"),
                    ExpectedConditions::elementToBeClickable).click();
            });
        }
    }

    public void setGeoPair(String place, String coordinates) {
        IntStream.range(0, 2).forEach((i) -> {
            String appBaseXPath = ".//input[contains(@name, 'mods:subjectGEO[1]')]/following-sibling::div[contains(@class, 'editorToolsApp')]";

            if(i==1) {
                String addCoordinateButton = appBaseXPath + "//a[contains(@class, 'add-coordinate')]";
                driver.waitAndFindElement(By.xpath(addCoordinateButton)).click();
            } else {
                String searchInputXPath = appBaseXPath + "//input[contains(@class, 'search-topic')]";
                WebElement searchInput = driver.waitAndFindElement(By.xpath(searchInputXPath));
                searchInput.click();
                searchInput.sendKeys("Jena");
                searchInput.sendKeys(Keys.ENTER);
                String searchAddCustomXPath = appBaseXPath + "//button[contains(@class, 'search-add-custom')]";
                WebElement searchAddCustom = driver.waitAndFindElement(By.xpath(searchAddCustomXPath));
                searchAddCustom.click();;
            }
            if (i == 0) {
                WebElement selectElement = driver
                    .waitAndFindElement(By.xpath(appBaseXPath + "//select[contains(@class, 'custom-type-select')]"));
                new Select(selectElement).selectByValue("Geographic");
            } else {
                WebElement selectElement = driver
                    .waitAndFindElement(By.xpath(appBaseXPath + "//select[contains(@class, 'custom-type-select')]"));
                new Select(selectElement).selectByValue("Cartographics");

                driver.waitAndFindElement(
                    By.xpath(
                        appBaseXPath + "//div[label[contains(text(), 'Koordinaten')]]/following-sibling::div/button"))
                    .click();
            }

            WebElement topicInput = driver.waitAndFindElement(By.xpath(appBaseXPath + "//input[contains(@id, "
                + (i == 0 ? "'geographic'" : "'coordinates'") + ") and contains(@class, 'form-control')]"));
            topicInput.clear();
            if (i == 0) {
                topicInput.sendKeys(place);
            } else {
                topicInput.sendKeys(coordinates);
            }

            // the add button is bound to the validity of the entered subject, so it enables itself
            // as soon as the editor tools app accepted the input
            driver.waitAndFindElement(By.xpath(appBaseXPath + "//button[contains(@class, 'custom-add')]"),
                ExpectedConditions::elementToBeClickable).click();
        });
    }

    public void setClassifications(List<MIRDNBClassification> classifications) {
        setClassifications(classifications, 0);
    }

    public void setClassifications(List<MIRDNBClassification> classifications, int offset) {
        if (classifications.size() > 0) {
            if (classifications.size() > 1) {
                IntStream.range(1, classifications.size()).forEach((n) -> clickRepeaterAndWait("mods:classification",
                    ".//select[contains(@name, 'mods:classification[" + (n + 1 + offset) + "]')]"));
            }

            IntStream.range(0, classifications.size()).forEach(i -> {
                String xp = "mods:classification[" + (i + 1 + offset) + "]";
                MIRDNBClassification classification = classifications.get(i);
                new Select(driver.waitAndFindElement(By.xpath(".//select[contains(@name, '" + xp + "')]")))
                    .selectByValue(classification.getValue());
            });
        }
    }

    public void setAuthors(List<String> names) {
        setAuthors(names, 0);
    }

    public void setAuthors(List<String> names, int fieldOffset) {
        if (names.size() > 0) {
            if (names.size() > 1) {
                IntStream.range(1, names.size()).forEach((n) -> clickRepeaterAndWait("mods:name",
                    ".//input[contains(@name, 'mods:name[" + (n + 1 + fieldOffset) + "]/mods:displayForm')]"));
            }

            IntStream.range(0, names.size()).forEach(i -> {
                String inputPath = ".//input[contains(@id,'personLabel-1-" + (i + 1 + fieldOffset) + "')]";
                searchAndApplyPerson(inputPath, names.get(i));
            });
        }
    }

    public void setAuthor(String name) {
        searchAndApplyPerson(".//input[contains(@id,'personLabel-')]", name);
    }

    /**
     * Types <code>name</code> into the name search app addressed by <code>inputPath</code>, runs the search and
     * applies the first hit of the Lobid provider.
     * <p>
     * Every step waits for the state the name search app (<code>mir-module/src/main/ts/src/editor/person-search</code>)
     * reaches when it is done:
     * <ul>
     *   <li>the provider tab carries the CSS class <code>disabled</code> while the provider is still searching and
     *       while it has no hits, so it becomes clickable exactly when results are rendered,</li>
     *   <li><code>applyName()</code> writes the display form of the chosen hit into the search input only after the
     *       animations it awaits have finished, so the input value is the post condition of applying a person,</li>
     *   <li>clicking outside closes the result card, so its disappearance is the post condition of the blur.</li>
     * </ul>
     */
    private void searchAndApplyPerson(String inputPath, String name) {
        String appPath = inputPath + "/../../..";
        String lobidTabPath = appPath + "//a[contains(text(),'" + LOBID_PROVIDER + "')";

        driver.waitAndFindElement(By.xpath(inputPath)).sendKeys(name);
        driver.waitAndFindElement(By.xpath(inputPath + "/.././/button[contains(text(), 'Suchen')]")).click();

        // the provider tab keeps the class 'disabled' while the provider is searching and while it has no hits
        driver.waitAndFindElement(By.xpath(lobidTabPath + " and not(contains(@class, 'disabled'))]"),
            ExpectedConditions::elementToBeClickable).click();
        // 'active' is bound to the selected provider, so it marks the render that shows this provider's hits
        driver.waitAndFindElement(By.xpath(lobidTabPath + " and contains(@class, 'active')]"));

        WebElement applyPerson = driver.waitAndFindElement(
            By.xpath(appPath + "//i[contains(@class,'applyPerson')]"), ExpectedConditions::elementToBeClickable);
        String displayForm = driver
            .waitAndFindElement(applyPerson, By.xpath("./../..//span[contains(@class,'result-title')]"))
            .getText();
        applyPerson.click();
        // applyName() copies the display form of the chosen hit into the search input, but only after the
        // animations it awaits have finished
        driver.waitFor(webDriver -> displayForm.equals(
            webDriver.findElement(By.xpath(inputPath)).getDomProperty("value")));

        clickOutside();
        driver.waitFor(ExpectedConditions.invisibilityOfElementLocated(
            By.xpath(appPath + "//div[contains(@class,'search-completion')]")));
    }

    public void setAccessConditions(MIRLicense ac) {
        new Select(
            driver.waitAndFindElement(By.xpath(".//select[contains(@name, 'mods:accessCondition') and (option/@value='"
                + ac.getValue() + "' or optgroup/option/@value='" + ac.getValue() + "')]")))
                    .selectByValue(ac.getValue());
    }

    public void setAccessConditions(MIRAccess ac) {
        new Select(
            driver.waitAndFindElement(By.xpath(".//select[contains(@name, 'mods:accessCondition') and (option/@value='"
                + ac.getValue() + "' or optgroup/option/@value='" + ac.getValue() + "')]")))
                    .selectByValue(ac.getValue());
    }

    public void setRightsHolder(String rightsHolder) {
        setInputText("cmd:rights.holder/cmd:name", rightsHolder);
    }

    public void setNote(String note) {
        setTextAreaText("mods:note", note);
    }

    public void setNotes(List<String> notes) {
        // TODO: maybe add type
        if (notes.size() > 0) {
            if (notes.size() > 1) {
                IntStream.range(1, notes.size()).forEach(n -> clickRepeaterAndWait("mods:note",
                    ".//textarea[contains(@name, 'mods:note[" + (n + 1) + "]')]"));
            }

            IntStream.range(0, notes.size()).forEach(i -> {
                String inputXP = "mods:note[" + (i + 1) + "]";
                String note = notes.get(i);
                setTextAreaText(inputXP, note);
            });
        }
    }

    public void setExtend(String extend) {
        setInputText("mods:physicalDescription[1]/mods:extent[1]", extend);
    }

    public void setIssueDate(String issueDate) {
        setInputText("mods:originInfo[1]/mods:dateIssued[1]", issueDate);
    }

    public void setIssueDate(String from, String to) {
        // TODO: fixme element not found
        //setInputText("mods:originInfo/mods:dateIssued", from);
        //setInputText("mods:originInfo/mods:dateIssued[2]", to);
    }

    public void save() {
        clickAndWaitForPageLoad(By.xpath(".//button[@type='submit' and contains(text(), 'Speichern')]"));
    }

    public void setRelatedTitle(String title) {
        setInputText("mods:relatedItem[1]/mods:titleInfo[1]/mods:title[1]", title);
    }

    private void setByValueXpath(String valueXpath, String value) {
        WebElement webElement = driver
            .waitAndFindElement(By.xpath(".//input[contains(@data-valuexpath, \"" + valueXpath + "\")]"));
        webElement.clear();
        webElement.sendKeys(value);
    }

    public void setISSNValueXpath(String issn) {
        setByValueXpath("mods:mods/mods:identifier[@type='issn']", issn);
    }

    public void setISBNValueXpath(String isbn) {
        setByValueXpath("mods:mods/mods:identifier[@type='isbn']", isbn);
    }

    public void setISBN(String isbn) {
        setInputText("mods:mods[1]/mods:identifier", isbn);
    }

    public void setShelfLocator(String shelfLocator) {
        setInputText("mods:location[1]/mods:shelfLocator[1]", shelfLocator);
    }

    public void setVolume(String volume) {
        setInputText("mods:relatedItem[1]/mods:part[1]/mods:detail[1]/mods:number[1]", volume);
    }

    public void setExtend(String start, String end) {
        setInputText("mods:relatedItem[1]/mods:part[1]/mods:extent[1]/mods:list[1]", start + " - " + end);
    }

    public void setLinks(List<String> links) {
        if (links.size() > 0) {
            if (links.size() > 1) {
                IntStream.range(1, links.size()).forEach((n) -> clickRepeaterAndWait("mods:url",
                    ".//input[contains(@name, 'mods:location[1]/mods:url[" + (n + 1) + "]')]"));
            }

            IntStream.range(0, links.size()).forEach(i -> {
                String xp = "mods:location[1]/mods:url[" + (i + 1) + "]";
                String link = links.get(i);
                setInputText(xp, link);
            });
        }
    }

    public void setNumber(String number) {
        setInputText("mods:relatedItem[1]/mods:part[1]/mods:detail[2]/mods:number[1]", number);
    }

    public boolean isTitleValidationMessageVisible() {
        return hasValidationText(MIRTestData.VALIDATION_TITLE) && this.hasInputTextError("mods:title");
    }

    public boolean isClassificationValidationMessageVisible() {
        return hasValidationText(MIRTestData.VALIDATION_CLASSIFICATION)
            && this.hasInputTextError("mods:classification");
    }

    public boolean isRightsValidationMessageVisible() {
        return hasValidationText(MIRTestData.VALIDATION_RIGHTS) && this.hasInputTextError("mods:accessCondition");
    }

    public boolean isGenreValidationMessageVisible() {
        return hasValidationText(MIRTestData.VALIDATION_GENRE) && this.hasInputTextError("mods:genre");
    }

    public void setDateCreated(String dateCreated) {
        setInputText("mods:dateCreated", dateCreated);
    }

    public void setDateType(String eventType) {
        new Select(driver.waitAndFindElement(By.cssSelector("select.date-select"))).selectByValue(eventType);
    }

    public WebElement getSimpleDateInput(String childElementName) {
        return driver.waitAndFindElement(By.xpath(
            ".//div[contains(@class, 'date-simple')]/input[contains(@name, '" + childElementName + "')]"));
    }

}
