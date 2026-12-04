<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:navigation2guidance="http://www.mycore.de/xslt/navigation2guidance"
  xmlns:xs="http://www.w3.org/2001/XMLSchema"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:param name="derivate-id" as="xs:string" />
  <xsl:param name="alias-enabled" as="xs:boolean" />
  <xsl:param name="alias-path" as="xs:string?" />

  <xsl:mode on-no-match="shallow-copy" />

  <!-- already migrated root element -->
  <xsl:template match="/guidance">
    <xsl:copy-of select="." />
  </xsl:template>

  <!-- not yet migrated root element -->
  <xsl:template match="/item">
    <guidance>
      <xsl:variable name="banner" select="navigation2guidance:normalize-ref(@banner)" />
      <xsl:variable name="file-node-servlet-path" select="'servlets/MCRFileNodeServlet/'" />
      <xsl:variable name="local-banner-prefix" select="concat($file-node-servlet-path, $derivate-id, '/')" />
      <title>
        <xsl:apply-templates select="label" />
      </title>
      <xsl:if test="$banner">
        <banner>
          <xsl:variable name="servlet-path"
            select="'servlets/MCRDerivateContentTransformerServlet/'" />
          <xsl:variable name="servlet-derivate-path" select="concat($servlet-path, $derivate-id, '/')" />
          <xsl:if test="$banner">
            <xsl:variable name="alias-ref-suffix" select="substring-after($banner, $alias-path)" />
            <xsl:choose>
              <xsl:when test="starts-with($banner, 'http://') or starts-with($banner, 'https://')">
                <link href="{$banner}" />
              </xsl:when>
              <xsl:when test="contains($banner, '%')">
                <link ref="{$banner}" />
              </xsl:when>
              <xsl:when test="$alias-enabled and ($banner, concat($banner, '/'))=$alias-path">
                <link aref="" />
              </xsl:when>
              <xsl:when test="$alias-enabled and starts-with($banner, $alias-path)">
                <link aref="{$alias-ref-suffix}" />
              </xsl:when>
              <xsl:when test="starts-with($banner, $servlet-derivate-path)">
                <link file="{substring($banner, string-length($servlet-derivate-path) + 1)}" />
              </xsl:when>
              <xsl:otherwise>
                <link ref="{$banner}" />
              </xsl:otherwise>
            </xsl:choose>
          </xsl:if>
        </banner>
      </xsl:if>
      <items search="true">
        <xsl:apply-templates select="item | comment()" />
      </items>
    </guidance>
  </xsl:template>

  <!-- not yet migrated inner element -->
  <xsl:template match="item">
    <item>
      <xsl:variable name="ref" select="navigation2guidance:normalize-ref(@ref)" />
      <xsl:variable name="servlet-path" select="'servlets/MCRDerivateContentTransformerServlet/'" />
      <xsl:variable name="servlet-derivate-path" select="concat($servlet-path, $derivate-id, '/')" />
      <xsl:if test="$ref">
        <xsl:variable name="alias-ref-suffix" select="substring-after($ref, $alias-path)" />
        <xsl:choose>
          <xsl:when test="starts-with($ref, 'http://') or starts-with($ref, 'https://')">
            <link href="{$ref}" />
          </xsl:when>
          <xsl:when test="contains($ref, '%')">
            <link ref="{$ref}" />
          </xsl:when>
          <xsl:when test="$alias-enabled and ($ref, concat($ref, '/'))=$alias-path">
            <link aref="" />
          </xsl:when>
          <xsl:when test="$alias-enabled and starts-with($ref, $alias-path)">
            <link aref="{$alias-ref-suffix}" />
          </xsl:when>
          <xsl:when test="starts-with($ref, $servlet-derivate-path)">
            <link file="{substring($ref, string-length($servlet-derivate-path) + 1)}" />
          </xsl:when>
          <xsl:otherwise>
            <link ref="{$ref}" />
          </xsl:otherwise>
        </xsl:choose>
      </xsl:if>
      <xsl:apply-templates />
    </item>
  </xsl:template>


  <xsl:function name="navigation2guidance:normalize-ref" as="xs:string">
    <xsl:param name="ref" as="xs:string" />
    <xsl:sequence select="normalize-space(if (starts-with($ref, '/')) then substring($ref, 2) else $ref)" />
  </xsl:function>

</xsl:stylesheet>


