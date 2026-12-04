<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:mirguidancepanel="http://www.mycore.de/xslt/mirguidancepanel"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:include href="resource:xslt/default-parameters.xsl" />
  <xsl:include href="xslInclude:functions" />
  <xsl:include href="resource:xslt/mir/guidance-panel/functions/mirguidancepanel.xsl" />

  <xsl:param name="current-lang" />
  <xsl:param name="default-lang" />

  <xsl:template match="/">

    <xsl:variable name="no-labels" as="element(label)*" />

    <xsl:variable name="labels" as="element(label)*">
      <xsl:element name="label">
        <xsl:attribute name="xml:lang" select="'fr'" />
        <xsl:value-of select="'Revue'" />
      </xsl:element>
      <xsl:element name="label">
        <xsl:attribute name="xml:lang" select="'de'" />
        <xsl:value-of select="'Zeitschrift'" />
      </xsl:element>
      <xsl:element name="label">
        <xsl:attribute name="xml:lang" select="'en'" />
        <xsl:value-of select="'Journal'" />
      </xsl:element>
    </xsl:variable>

    <results>
      <current-language
        actual="{mirguidancepanel:label($labels, 'en', 'de', 'fallback')}"
        expected="Journal" />
      <fallback-to-default-language
        actual="{mirguidancepanel:label($labels, 'es', 'de', 'fallback')}"
        expected="Zeitschrift" />
      <fallback-to-first-language
        actual="{mirguidancepanel:label($labels, 'es', 'it', 'fallback')}"
        expected="Revue" />
      <no-labels-fallback
        actual="{mirguidancepanel:label($no-labels, 'es', 'it', 'fallback')}"
        expected="fallback" />
      <no-labels
        actual="{mirguidancepanel:label($no-labels, 'es', 'it', '')}"
        expected="" />
    </results>

  </xsl:template>

</xsl:stylesheet>
