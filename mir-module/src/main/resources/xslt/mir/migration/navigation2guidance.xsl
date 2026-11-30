<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:param name="derivateId" select="'mir_derivate_00000001'" />

  <xsl:mode on-no-match="shallow-copy" />

  <!-- already migrated root element -->
  <xsl:template match="/guidance">
    <xsl:copy-of select="." />
  </xsl:template>

  <!-- not yet migrated root element -->
  <xsl:template match="/item">
    <guidance>
      <xsl:variable name="banner" select="if (starts-with(@banner, '/')) then substring(@banner, 2) else @banner" />
      <xsl:variable name="file-node-servlet-path" select="'servlets/MCRFileNodeServlet/'" />
      <xsl:variable name="local-banner-prefix" select="concat($file-node-servlet-path, $derivateId, '/')" />
      <title>
        <xsl:apply-templates select="label" />
      </title>
      <xsl:if test="$banner">
        <banners>
          <banner>
            <xsl:choose>
              <xsl:when test="starts-with($banner, $local-banner-prefix)">
                <image file="{substring($banner, string-length($local-banner-prefix) + 1)}" />
              </xsl:when>
              <xsl:when test="starts-with($banner, 'http://') or starts-with($banner, 'https://')">
                <image href="{$banner}" />
              </xsl:when>
              <xsl:otherwise>
                <image ref="{$banner}" />
              </xsl:otherwise>
            </xsl:choose>
          </banner>
        </banners>
      </xsl:if>
      <items search="true">
        <xsl:apply-templates select="item | comment()" />
      </items>
    </guidance>
  </xsl:template>

  <!-- not yet migrated inner element -->
  <xsl:template match="item">
    <item>
      <xsl:variable name="ref" select="if (starts-with(@ref, '/')) then substring(@ref, 2) else @ref" />
      <xsl:variable name="derivate-content-servlet-path" select="'servlets/MCRDerivateContentTransformerServlet/'" />
      <xsl:variable name="local-ref-prefix" select="concat($derivate-content-servlet-path, $derivateId, '/')" />
      <xsl:if test="$ref">
        <xsl:choose>
          <xsl:when test="starts-with($ref, $local-ref-prefix) and ends-with($ref, '.xml')">
            <link file="{substring($ref, string-length($local-ref-prefix) + 1)}" />
          </xsl:when>
          <xsl:when test="starts-with($ref, 'http://') or starts-with($ref, 'https://')">
            <link href="{$ref}" />
          </xsl:when>
          <xsl:otherwise>
            <link ref="{$ref}" />
          </xsl:otherwise>
        </xsl:choose>
      </xsl:if>
      <xsl:apply-templates />
    </item>
  </xsl:template>

</xsl:stylesheet>
