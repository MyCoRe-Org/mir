<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:mirguidancepanel="http://www.mycore.de/xslt/mirguidancepanel"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:include href="resource:xslt/default-parameters.xsl" />
  <xsl:include href="xslInclude:functions" />
  <xsl:include href="resource:xslt/mir/guidance-panel/functions/mirguidancepanel.xsl" />

  <xsl:template match="/">

    <xsl:variable name="derivate-id" select="'mycore_mods_00000001'" />
    <xsl:variable name="main-file" select="'guidance.xml'" />
    <xsl:variable name="base-url" select="'http://localhost/'" />
    <xsl:variable name="servlet-path" select="'servlets/MCRDerivateContentTransformerServlet/'"/>
    <xsl:variable name="base-path" select="'base/'" />
    <xsl:variable name="default" select="'http://localhost:8080/default'" />

    <results>

      <xsl:variable name="link-with-no-attribute" as="element()">
        <xsl:element name="link" />
      </xsl:variable>
      <link-with-no-attribute
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-no-attribute, $base-url, $base-path, $default)}"
        expected="{$default}" />

      <xsl:variable name="href" select="'http://localhost:8080/href'" />
      <xsl:variable name="link-with-href-attribute" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="href" select="$href" />
        </xsl:element>
      </xsl:variable>
      <link-with-href-attribute
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-href-attribute, $base-url, $base-path, $default)}"
        expected="{$href}" />

      <xsl:variable name="href-robustness" select="' http://localhost:8080/href?query=%3F#fragment'" />
      <xsl:variable name="link-with-href-attribute-robustness" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="href" select="$href-robustness" />
        </xsl:element>
      </xsl:variable>
      <link-with-href-attribute-robustness
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-href-attribute-robustness, $base-url, $base-path, $default)}"
        expected="{normalize-space($href-robustness)}" />

      <xsl:variable name="link-with-bref-attribute" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="bref" select="'foo/bar'" />
        </xsl:element>
      </xsl:variable>
      <link-with-bref-attribute
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-bref-attribute, $base-url, 'base/', $default)}"
        expected="{concat($base-url, 'base/foo/bar')}" />

      <xsl:variable name="link-with-bref-attribute-robustness" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="bref" select="' /foo?query=%3F#fragment'" />
        </xsl:element>
      </xsl:variable>
      <link-with-bref-attribute-robustness
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-bref-attribute-robustness, $base-url, ' /base%23', $default)}"
        expected="{concat($base-url,'base%23/foo?query=%3F#fragment')}" />

      <xsl:variable name="link-with-ref-attribute" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="ref" select="'foo/bar'" />
        </xsl:element>
      </xsl:variable>
      <link-with-ref-attribute
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-ref-attribute, $base-url, $base-path, $default)}"
        expected="{concat($base-url, 'foo/bar')}" />

      <xsl:variable name="link-with-ref-attribute-robustness" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="ref" select="' /foo?query=%3F#fragment '" />
        </xsl:element>
      </xsl:variable>
      <link-with-ref-attribute-robustness
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-ref-attribute-robustness, $base-url, $base-path, $default)}"
        expected="{concat($base-url, 'foo?query=%3F#fragment')}" />

      <xsl:variable name="link-with-file-attribute" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="file" select="'foo/bar.xml'" />
        </xsl:element>
      </xsl:variable>
      <link-with-file-attribute
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-file-attribute, $base-url, $base-path, $default)}"
        expected="{concat($base-url, $servlet-path, $derivate-id,'/foo/bar.xml')}" />

      <xsl:variable name="link-with-file-attribute-robustness" as="element()">
        <xsl:element name="link">
          <xsl:attribute name="file" select="' /foo#23/bar#42.xml '" />
        </xsl:element>
      </xsl:variable>
      <link-with-file-attribute-robustness
        actual="{mirguidancepanel:choose-link-href($derivate-id, $main-file,
          $link-with-file-attribute-robustness, $base-url, $base-path, $default)}"
        expected="{concat($base-url, $servlet-path, $derivate-id,'/foo%2323/bar%2342.xml')}" />

    </results>
  </xsl:template>

</xsl:stylesheet>
