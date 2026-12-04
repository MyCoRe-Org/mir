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
    <xsl:variable name="servlet-path" select="'servlets/MCRFileNodeServlet/'"/>
    <xsl:variable name="alias-path" select="'alias'" />
    <xsl:variable name="default-path" select="'default'" />

    <results>

      <xsl:variable name="image-with-no-attribute" as="element()">
        <xsl:element name="image" />
      </xsl:variable>
      <image-with-no-attribute-and-no-default
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-no-attribute, $base-url, $alias-path, ())}"
        expected="" />

      <image-with-no-attribute-and-default
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-no-attribute, $base-url, $alias-path, 'default')}"
        expected="{$base-url}default" />

      <image-with-no-attribute-and-default-robustness
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-no-attribute, $base-url, $alias-path, ' /default?23 ')}"
        expected="{$base-url}default?23" />

      <xsl:variable name="image-with-href-attribute" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="href" select="'http://localhost:8080/href'" />
        </xsl:element>
      </xsl:variable>
      <image-with-href-attribute
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-href-attribute, $base-url, $alias-path, $default-path)}"
        expected="http://localhost:8080/href" />

      <xsl:variable name="image-with-href-attribute-robustness" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="href" select="' http://localhost:8080/href?query=%3F#fragment '" />
        </xsl:element>
      </xsl:variable>
      <image-with-href-attribute-robustness
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-href-attribute-robustness, $base-url, $alias-path, $default-path)}"
        expected="http://localhost:8080/href?query=%3F#fragment" />

      <xsl:variable name="image-with-ref-attribute" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="ref" select="'foo/bar'" />
        </xsl:element>
      </xsl:variable>
      <image-with-ref-attribute
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-ref-attribute, $base-url, $alias-path, $default-path)}"
        expected="{$base-url}foo/bar" />

      <xsl:variable name="image-with-ref-attribute-robustness" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="ref" select="' /foo?query=%3F#fragment '" />
        </xsl:element>
      </xsl:variable>
      <image-with-ref-attribute-robustness
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-ref-attribute-robustness, $base-url, $alias-path, $default-path)}"
        expected="{$base-url}foo?query=%3F#fragment" />

      <xsl:variable name="image-with-aref-attribute" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="aref" select="'foo/bar'" />
        </xsl:element>
      </xsl:variable>
      <image-with-aref-attribute
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-aref-attribute, $base-url, 'alias/', $default-path)}"
        expected="{$base-url}alias/foo/bar" />

      <xsl:variable name="image-with-aref-attribute-robustness" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="aref" select="' /foo?/bar# '" />
        </xsl:element>
      </xsl:variable>
      <image-with-aref-attribute-robustness
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-aref-attribute-robustness, $base-url, ' /alias?23 ', $default-path)}"
        expected="{$base-url}alias?23/foo%3F/bar%23" />

      <xsl:variable name="image-with-file-attribute" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="file" select="'foo/bar.xml'" />
        </xsl:element>
      </xsl:variable>
      <image-with-file-attribute
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-file-attribute, $base-url, $alias-path, $default-path)}"
        expected="{$base-url}{$servlet-path}{$derivate-id}/foo/bar.xml" />

      <xsl:variable name="image-with-file-attribute-robustness" as="element()">
        <xsl:element name="image">
          <xsl:attribute name="file" select="' /foo?/bar#.xml '" />
        </xsl:element>
      </xsl:variable>
      <image-with-file-attribute-robustness
        actual="{mirguidancepanel:choose-image-src($derivate-id, $main-file,
          $image-with-file-attribute-robustness, $base-url, $alias-path, $default-path)}"
        expected="{$base-url}{$servlet-path}{$derivate-id}/foo%3F/bar%23.xml" />

    </results>
  </xsl:template>

</xsl:stylesheet>
